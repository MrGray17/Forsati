import { fileURLToPath } from "node:url";
process.chdir(fileURLToPath(new URL("..", import.meta.url)));
import { chromium } from "../frontend/node_modules/playwright/index.mjs";
import { createRequire } from "node:module";
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import {
  visualFixtureRoutes,
  fixtureJobs,
} from "../frontend/e2e/visual-fixtures.ts";
const require = createRequire(
  new URL("../frontend/package.json", import.meta.url),
);
const { default: AxeBuilder } = require("@axe-core/playwright");
const base = process.env.DESIGN_BASE_URL ?? "http://127.0.0.1:5173";
const output = "docs/design/screenshots";
mkdirSync(output, { recursive: true });
const cases = [
  ["landing", "/", false],
  ["explorer-empty", "/offres", false],
  ["market-empty", "/marche", false],
  ["login", "/connexion", false],
  ["register", "/connexion", false],
  ["not-found", "/page-absente", false],
  ["explorer", "/offres", true],
  ["detail", "/offres/" + fixtureJobs[0].id, true],
  ["market", "/marche", true],
  ["dashboard", "/espace", true],
  ["profile", "/espace/profil", true],
  ["cv", "/espace/cv", true],
  ["recommendations", "/espace/recommandations", true],
  ["skills", "/espace/competences", true],
  ["favorites", "/espace/favoris", true],
  ["alerts", "/espace/alertes", true],
  ["admin", "/admin", true],
  ["comparison", "/offres", true],
  ["landing-dark", "/", false],
  ["explorer-dark", "/offres", true],
  ["error", "/offres", true],
  ["loading", "/offres", true],
];
const browser = await chromium.launch({ channel: "chromium", headless: true });
const replay = !!(process.env.DESIGN_WIDTHS || process.env.DESIGN_CASES);
const results = replay
  ? JSON.parse(
      readFileSync("docs/design/visual-results.json", "utf8"),
    ).results.map((r) => ({ ...r, base: r.base ?? "http://127.0.0.1:5173" }))
  : [];
const widths = process.env.DESIGN_WIDTHS?.split(",").map(Number) ?? [
  1440, 1024, 768, 390,
];
const selectedCases = process.env.DESIGN_CASES?.split(",");
try {
  for (const width of widths) {
    for (const [name, path, synthetic] of cases) {
      if (selectedCases && !selectedCases.includes(name)) continue;
      const context = await browser.newContext({
        viewport: { width, height: width === 390 ? 844 : 1000 },
        reducedMotion: "reduce",
      });
      const page = await context.newPage();
      const errors = [];
      page.on("pageerror", (error) => errors.push(error.message));
      await page.addInitScript(
        ({ role, dark, synthetic }) => {
          localStorage.setItem("forsati-theme", dark ? "dark" : "light");
          if (synthetic)
            sessionStorage.setItem(
              "forsati-session",
              JSON.stringify({
                token: "synthetic-browser-fixture-not-real",
                id: "synthetic-browser-user",
                role,
              }),
            );
        },
        {
          role: name === "admin" ? "ADMIN" : "CANDIDATE",
          dark: name.endsWith("dark"),
          synthetic,
        },
      );
      if (synthetic) {
        await visualFixtureRoutes(page);
        await page.route("**/api/v1/sources", (r) =>
          r.fulfill({
            json: [
              {
                id: "synthetic-visual-source",
                name: "Source fictive de test",
                url: "https://example.invalid",
                enabled: false,
                authorization_status: "PENDING",
              },
            ],
          }),
        );
      }
      if (name === "error")
        await page.route("**/api/v1/jobs**", (r) =>
          r.fulfill({ status: 503, json: { code: "SERVICE_UNAVAILABLE" } }),
        );
      if (name === "loading")
        await page.route("**/api/v1/jobs**", async (r) => {
          await new Promise((resolve) => setTimeout(resolve, 12000));
          await r
            .fulfill({ json: { items: [], total: 0, page: 0, size: 12 } })
            .catch(() => {});
        });
      await page.goto(base + path, {
        waitUntil: name === "loading" ? "domcontentloaded" : "networkidle",
      });
      await page.evaluate(() => document.fonts.ready);
      if (name === "register")
        await page.getByRole("button", { name: /Créer un compte/ }).click();
      if (name === "comparison") {
        const picks = page.getByRole("checkbox", {
          name: /Comparer cette opportunité/,
        });
        await picks.nth(0).check();
        await picks.nth(1).check();
        await page
          .getByRole("button", { name: "Comparer", exact: true })
          .click();
      }
      if (name === "loading") await page.getByRole("status").first().waitFor();
      if (synthetic)
        await page.evaluate(() => {
          const mark = document.createElement("div");
          mark.textContent = "DONNÉES SYNTHÉTIQUES · TEST VISUEL";
          mark.setAttribute("data-visual-fixture", "true");
          Object.assign(mark.style, {
            position: "fixed",
            bottom: "0",
            left: "0",
            right: "0",
            zIndex: "99999",
            padding: "5px",
            textAlign: "center",
            background: "#38240D",
            color: "#FDFBD4",
            font: "bold 10px Manrope, sans-serif",
            pointerEvents: "none",
          });
          document.body.append(mark);
        });
      const metrics = await page.evaluate(() => ({
        viewport: innerWidth,
        scrollWidth: document.documentElement.scrollWidth,
        serifLoaded: document.fonts.check('16px "Instrument Serif"'),
        interfaceLoaded: document.fonts.check('16px "Manrope Variable"'),
      }));
      const axe = await new AxeBuilder({ page })
        .withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"])
        .analyze();
      const screenshot = `${name}-${width}.png`;
      await page.screenshot({
        path: output + "/" + screenshot,
        fullPage: true,
        animations: "disabled",
      });
      const previous = results.findIndex(
        (r) => r.name === name && r.width === width,
      );
      if (previous >= 0) results.splice(previous, 1);
      results.push({
        name,
        base,
        path,
        width,
        synthetic: !!synthetic,
        screenshot,
        metrics,
        errors,
        violations: axe.violations.map((v) => ({
          id: v.id,
          impact: v.impact,
          description: v.description,
          nodes: v.nodes.map((n) => ({
            target: n.target,
            summary: n.failureSummary,
          })),
        })),
        incomplete: axe.incomplete.map((v) => ({
          id: v.id,
          nodes: v.nodes.length,
          details: v.nodes.map((n) => ({
            target: n.target,
            summary: n.failureSummary,
          })),
        })),
      });
      writeFileSync(
        "docs/design/visual-results.json",
        JSON.stringify(
          {
            date: "2026-12-12",
            base,
            engine: "Playwright Chromium + axe-core; reduced motion",
            results,
          },
          null,
          2,
        ),
      );
      console.log(
        name,
        width,
        metrics.scrollWidth > width ? "OVERFLOW" : "",
        axe.violations.map((v) => v.id).join(","),
      );
      await context.close();
    }
  }
} finally {
  await browser.close();
}
writeFileSync(
  "docs/design/gallery.html",
  '<!doctype html><html lang="fr"><meta charset="utf-8"><title>Forsati — vérification visuelle</title><style>body{font:16px system-ui;background:#FDFBD4;color:#38240D;margin:32px}section{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:12px;margin-bottom:40px}img{width:100%;border:1px solid #713600}a{color:inherit}h2{grid-column:1/-1}</style><h1>Forsati — captures réelles du navigateur</h1><p>12 décembre 2026 · Les vues simulées portent une mention visible et ne modifient aucune base.</p>' +
    cases
      .map(
        ([name]) =>
          "<section><h2>" +
          name +
          "</h2>" +
          results
            .filter((r) => r.name === name)
            .map(
              (r) =>
                `<a href="screenshots/${r.screenshot}">${r.width}px${r.synthetic ? " · synthétique" : ""}<img loading="lazy" src="screenshots/${r.screenshot}"></a>`,
            )
            .join("") +
          "</section>",
      )
      .join(""),
);
const failures = results.filter(
  (r) =>
    r.violations.length ||
    r.errors.length ||
    r.metrics.scrollWidth > r.width ||
    !r.metrics.serifLoaded ||
    !r.metrics.interfaceLoaded,
);
console.log(
  JSON.stringify({ captures: results.length, failed: failures.length }),
);
if (failures.length) process.exitCode = 1;
