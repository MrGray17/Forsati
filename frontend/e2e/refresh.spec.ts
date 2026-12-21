import { test, expect } from "@playwright/test";
import type { Page } from "@playwright/test";
import { fixtureJobs, visualFixtureRoutes } from "./visual-fixtures";

const id = "00000000-0000-4000-8000-000000000009";
const view = (state: string) => ({
  id,
  state,
  sources: ["cih", "jawb"],
  results: [],
  currentSource: null,
  finishedAt: null,
  nextAllowedAt: "2026-12-12T15:00:00Z",
  availableJobs: 3,
});
async function loginFixture(page: Page) {
  await page.addInitScript(() =>
    sessionStorage.setItem(
      "forsati-session",
      JSON.stringify({
        id: "synthetic-refresh-user",
        token: "synthetic-browser-token-not-real",
        role: "CANDIDATE",
      }),
    ),
  );
}

test("refresh follows progress, rejects duplicate clicks, reloads jobs and preserves filters", async ({
  page,
}) => {
  await visualFixtureRoutes(page);
  await loginFixture(page);
  let posts = 0,
    polls = 0,
    updated = false;
  await page.route("**/api/v1/jobs**", (route) =>
    route.fulfill({
      json: {
        items: updated
          ? [
              ...fixtureJobs,
              {
                ...fixtureJobs[0],
                id: "00000000-0000-4000-8000-000000000008",
                facts: {
                  ...fixtureJobs[0].facts,
                  title: "Nouvelle annonce SYNTHÉTIQUE de test",
                },
              },
            ]
          : fixtureJobs,
        total: updated ? 4 : 3,
        page: 0,
        size: 12,
      },
    }),
  );
  await page.route("**/api/v1/refresh", (route) => {
    if (route.request().method() === "POST") {
      posts++;
      return route.fulfill({
        status: 202,
        json: { started: true, refresh: view("QUEUED") },
      });
    }
    return route.fulfill({ json: { refresh: null } });
  });
  await page.route("**/api/v1/refresh/" + id, (route) => {
    polls++;
    updated = polls > 1;
    return route.fulfill({
      json: updated
        ? {
            ...view("FINISHED"),
            finishedAt: "2026-12-12T14:00:00Z",
            results: [
              { sourceId: "cih", state: "FINISHED" },
              { sourceId: "jawb", state: "FINISHED" },
            ],
          }
        : {
            ...view("RUNNING"),
            results: [{ sourceId: "cih", state: "FINISHED" }],
            currentSource: "jawb",
          },
    });
  });
  await page.goto("/offres?city=Rabat");
  await page
    .getByRole("button", { name: "Actualiser les offres", exact: true })
    .click();
  const busy = page.getByRole("button", {
    name: "Actualisation en cours…",
    exact: true,
  });
  await expect(busy).toBeDisabled();
  await busy.evaluate((button) => (button as HTMLButtonElement).click());
  expect(posts).toBe(1);
  await expect(
    page.getByRole("status", { name: "Suivi de l’actualisation" }),
  ).toContainText("1/2 sources traitées");
  await expect(
    page.getByRole("link", {
      name: "Nouvelle annonce SYNTHÉTIQUE de test",
      exact: true,
    }),
  ).toBeVisible();
  await expect(page).toHaveURL(
    (url) => url.searchParams.get("city") === "Rabat",
  );
  await expect(
    page.getByRole("button", { name: "Actualiser les offres", exact: true }),
  ).toBeEnabled();
  await expect(page.locator(".toast-stack").getByRole("status")).toContainText(
    "actualisée",
  );
  expect(posts).toBe(1);
});

test("guest refresh opens login without starting a collection", async ({
  page,
}) => {
  await visualFixtureRoutes(page);
  let posts = 0;
  page.on("request", (request) => {
    if (
      request.url().endsWith("/api/v1/refresh") &&
      request.method() === "POST"
    )
      posts++;
  });
  await page.goto("/offres?city=Rabat");
  await page
    .getByRole("button", { name: "Actualiser les offres", exact: true })
    .click();
  await expect(page).toHaveURL(/\/connexion$/);
  expect(posts).toBe(0);
  await expect(page.getByRole("alert")).toContainText("Connectez-vous");
});

test("refresh handles unavailable sources and partial failure without removing existing jobs", async ({
  page,
}) => {
  await visualFixtureRoutes(page);
  await loginFixture(page);
  let posts = 0;
  await page.route("**/api/v1/refresh", (route) => {
    if (route.request().method() !== "POST")
      return route.fulfill({ json: { refresh: null } });
    posts++;
    return posts === 1
      ? route.fulfill({ status: 409, json: { code: "NO_ACTIVE_SOURCES" } })
      : route.fulfill({
          status: 202,
          json: { started: true, refresh: view("QUEUED") },
        });
  });
  await page.route("**/api/v1/refresh/" + id, (route) =>
    route.fulfill({
      json: {
        ...view("PARTIAL"),
        finishedAt: "2026-12-12T14:00:00Z",
        results: [
          { sourceId: "cih", state: "FAILED" },
          { sourceId: "jawb", state: "FINISHED" },
        ],
      },
    }),
  );
  await page.goto("/offres");
  await page
    .getByRole("button", { name: "Actualiser les offres", exact: true })
    .click();
  await expect(page.getByRole("alert")).toContainText(
    "Aucune source de collecte",
  );
  await page
    .getByRole("button", { name: "Actualiser les offres", exact: true })
    .click();
  await expect(
    page.getByRole("status", { name: "Suivi de l’actualisation" }),
  ).toContainText("Certaines sources n’ont pas répondu");
  await expect(page.locator(".job-card")).toHaveCount(3);
  await expect(
    page.getByRole("button", { name: "Actualiser les offres", exact: true }),
  ).toBeEnabled();
});
