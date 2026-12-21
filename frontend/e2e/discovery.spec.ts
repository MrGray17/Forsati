import { test, expect } from "@playwright/test";
import { fixtureJobs, visualFixtureRoutes } from "./visual-fixtures";

test("discovery filters, comparison dialog, keyboard close and favorite feedback work", async ({
  page,
}) => {
  await visualFixtureRoutes(page);
  await page.addInitScript(() =>
    sessionStorage.setItem(
      "forsati-session",
      JSON.stringify({
        token: "synthetic-browser-fixture-not-real",
        id: "synthetic-browser-user",
        role: "CANDIDATE",
      }),
    ),
  );
  await page.goto("/offres");
  await page
    .getByRole("combobox", { name: "Domaine", exact: true })
    .selectOption("Software Engineering");
  await page
    .getByRole("combobox", { name: "Contrat", exact: true })
    .selectOption("Stage");
  await page.getByRole("button", { name: "Rechercher", exact: true }).click();
  await expect(page).toHaveURL(
    (url) =>
      url.searchParams.get("domain") === "Software Engineering" &&
      url.searchParams.get("contract") === "Stage",
  );
  await page
    .getByRole("checkbox", { name: /Comparer cette opportunité/ })
    .nth(0)
    .check();
  await page
    .getByRole("checkbox", { name: /Comparer cette opportunité/ })
    .nth(1)
    .check();
  await page.getByRole("button", { name: "Comparer", exact: true }).click();
  const dialog = page.getByRole("dialog");
  await expect(dialog).toBeVisible();
  await expect(
    dialog.getByText("Atelier Exemple (fictif)", { exact: true }),
  ).toBeVisible();
  await page.keyboard.press("Tab");
  await expect(dialog.locator(":focus")).toHaveCount(1);
  await page.keyboard.press("Escape");
  await expect(dialog).not.toBeVisible();
  await page
    .getByRole("button", {
      name: "Enregistrer : " + fixtureJobs[1].facts.title,
      exact: true,
    })
    .click();
  await expect(page.locator(".toast-stack").getByRole("status")).toContainText(
    "enregistrée",
  );
  await expect(
    page.getByRole("button", {
      name: "Retirer des favoris : " + fixtureJobs[1].facts.title,
      exact: true,
    }),
  ).toHaveAttribute("aria-pressed", "true");
  await page.getByRole("button", { name: "Réinitialiser les filtres" }).click();
  await expect(page).toHaveURL((url) => url.searchParams.size === 0);
  await page.goto("/espace/favoris");
  const remove = page.getByRole("button", {
    name: "Retirer des favoris : " + fixtureJobs[1].facts.title,
    exact: true,
  });
  await remove.click();
  await expect(
    page.getByRole("link", { name: fixtureJobs[1].facts.title, exact: true }),
  ).toHaveCount(0);
  await page.goto("/offres");
  await expect(
    page.getByRole("button", {
      name: "Enregistrer : " + fixtureJobs[1].facts.title,
      exact: true,
    }),
  ).toHaveAttribute("aria-pressed", "false");
});

test("responsive navigation exposes its state and restores keyboard focus", async ({
  page,
}) => {
  await visualFixtureRoutes(page);
  await page.goto("/");
  const menu = page.getByRole("button", { name: "Ouvrir le menu" });
  if ((page.viewportSize()?.width ?? 1440) <= 640) {
    await menu.click();
    await expect(
      page.getByRole("button", { name: "Fermer le menu" }),
    ).toHaveAttribute("aria-expanded", "true");
    await page.keyboard.press("Tab");
    await page.keyboard.press("Escape");
    await expect(menu).toHaveAttribute("aria-expanded", "false");
    await expect(menu).toBeFocused();
  } else {
    await expect(
      page.getByRole("navigation", { name: "Navigation principale" }),
    ).toBeVisible();
    await expect(menu).toBeHidden();
  }
});
