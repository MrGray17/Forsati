import { test, expect } from "@playwright/test";
import { cvFixture } from "./pdf-fixture";

// Set E2E_REAL_BACKEND=1 only against an isolated empty local/CI database.
test("real API registration, confirmed profile, alerts, logout and account deletion", async ({
  page,
}, testInfo) => {
  test.skip(
    process.env.E2E_REAL_BACKEND !== "1",
    "Requires the isolated running backend, PostgreSQL and ML services.",
  );
  const email = `playwright-${testInfo.project.name}-${Date.now()}@example.test`;
  const password = "Only a synthetic browser test password";
  await page.goto("/connexion");
  await page
    .getByRole("button", { name: "Première visite ? Créer un compte" })
    .click();
  await page.getByLabel("Adresse e-mail", { exact: true }).fill(email);
  await page.getByLabel("Mot de passe", { exact: true }).fill(password);
  await page
    .getByRole("button", { name: "Créer mon compte", exact: true })
    .click();
  await expect(
    page.getByRole("heading", { name: /Un pas vers/ }),
  ).toBeVisible();
  await page.getByRole("link", { name: "Mon profil", exact: true }).click();
  await page
    .getByLabel("Compétences", { exact: true })
    .fill("Java, SQL, Excel");
  await page
    .getByLabel("Villes souhaitées", { exact: true })
    .fill("Rabat, Casablanca");
  await page.getByRole("button", { name: "Confirmer et enregistrer" }).click();
  await expect(page.getByRole("status")).toContainText(
    "confirmé et enregistré",
  );
  await page.reload();
  await expect(page.getByLabel("Compétences", { exact: true })).toHaveValue(
    "Java, SQL, Excel",
  );
  await page
    .getByRole("link", { name: "Analyser mon CV", exact: true })
    .click();
  await page
    .getByLabel(/Votre CV au format PDF/)
    .setInputFiles({
      name: "synthetic-cv.pdf",
      mimeType: "application/pdf",
      buffer: cvFixture(),
    });
  await page
    .getByRole("checkbox", { name: /J’accepte l’extraction temporaire/ })
    .check();
  await page
    .getByRole("button", { name: "Analyser le document", exact: true })
    .click();
  await expect(
    page.getByLabel("Compétences proposées", { exact: true }),
  ).toHaveValue("Java, SQL, Docker");
  await page
    .getByRole("checkbox", {
      name: "J’ai corrigé et je confirme ces compétences.",
    })
    .check();
  await page
    .getByRole("button", { name: "Confirmer l’ajout au profil", exact: true })
    .click();
  await expect(page.getByRole("status")).toContainText(
    "confirmées et ajoutées",
  );
  await page.getByRole("link", { name: "Alertes", exact: true }).click();
  await page.getByLabel("Mot-clé", { exact: true }).fill("Java");
  await page.getByRole("button", { name: "Créer l’alerte" }).click();
  await expect(
    page.getByRole("button", { name: "Supprimer Java" }),
  ).toBeVisible();
  await page.getByRole("button", { name: "Supprimer Java" }).click();
  await expect(
    page.getByRole("heading", { name: "Aucune recherche suivie" }),
  ).toBeVisible();
  await page
    .getByRole("button", { name: "Se déconnecter", exact: true })
    .click();
  await page.goto("/connexion");
  await page.getByLabel("Adresse e-mail", { exact: true }).fill(email);
  await page.getByLabel("Mot de passe", { exact: true }).fill(password);
  await page.getByRole("button", { name: "Se connecter", exact: true }).click();
  await page.getByRole("link", { name: "Mon profil", exact: true }).click();
  await page
    .getByRole("checkbox", {
      name: "Je confirme la suppression définitive de mon compte.",
    })
    .check();
  await page
    .getByRole("button", { name: "Supprimer mon compte", exact: true })
    .click();
  await expect(
    page.getByRole("heading", { name: /Le prochain chapitre/ }),
  ).toBeVisible();
});
