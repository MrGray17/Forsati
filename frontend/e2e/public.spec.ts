import { test, expect } from "@playwright/test";

test("landing, navigation, filters, empty state and responsive layout", async ({
  page,
}, testInfo) => {
  await page.route("**/api/v1/jobs**", (route) =>
    route.fulfill({ json: { items: [], total: 0, page: 0, size: 12 } }),
  );
  await page.route("**/api/v1/analytics", (route) =>
    route.fulfill({
      json: {
        total: 0,
        city: [],
        source_id: [],
        domains: [],
        contract_type: [],
        skills: [],
        period: [{ first: null, last: null }],
        sampleNotice: "Échantillon des sources collectées.",
      },
    }),
  );
  const errors: string[] = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.goto("/");
  await expect(
    page.getByRole("heading", { name: /Le prochain chapitre/ }),
  ).toBeVisible();
  await page.screenshot({
    path: `../docs/evidence/landing-${testInfo.project.name}.png`,
    fullPage: true,
  });
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= window.innerWidth,
    ),
  ).toBe(true);
  await page
    .getByRole("textbox", { name: "Métier ou compétence" })
    .fill("Java");
  await page
    .getByRole("button", { name: "Explorer les opportunités", exact: true })
    .click();
  await expect(page).toHaveURL(
    (url) => url.pathname === "/offres" && url.searchParams.get("q") === "Java",
  );
  await expect(
    page.getByRole("heading", { name: "Aucune opportunité pour le moment" }),
  ).toBeVisible();
  await page
    .getByRole("combobox", { name: "Opportunité", exact: true })
    .selectOption("PFE");
  await page.getByRole("button", { name: "Rechercher", exact: true }).click();
  await expect(page).toHaveURL(/type=PFE/);
  expect(errors).toEqual([]);
});

test("market shows zero as zero and theme toggle works", async ({ page }) => {
  await page.route("**/api/v1/analytics", (route) =>
    route.fulfill({
      json: {
        total: 0,
        city: [],
        source_id: [],
        domains: [],
        contract_type: [],
        skills: [],
        period: [{ first: null, last: null }],
        sampleNotice: "Échantillon non représentatif du marché entier.",
      },
    }),
  );
  await page.goto("/marche");
  await expect(
    page.getByText("Échantillon non représentatif du marché entier."),
  ).toBeVisible();
  await expect(page.getByText("Aucune donnée collectée.")).toHaveCount(5);
  await page.getByRole("button", { name: "Activer le thème sombre" }).click();
  await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");
});

test("network errors offer a working retry", async ({ page }) => {
  let fail = true;
  await page.route("**/api/v1/jobs**", (route) =>
    fail
      ? route.fulfill({ status: 503, json: { code: "SERVICE_UNAVAILABLE" } })
      : route.fulfill({ json: { items: [], total: 0, page: 0, size: 12 } }),
  );
  await page.goto("/offres");
  await expect(page.getByRole("alert")).toContainText("indisponible");
  fail = false;
  await page.getByRole("button", { name: "Réessayer" }).click();
  await expect(
    page.getByRole("heading", { name: "Aucune opportunité pour le moment" }),
  ).toBeVisible();
});
