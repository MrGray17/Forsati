import type { Page } from "@playwright/test";
import type { Analytics, Job, Profile, Recommendation } from "../src/api";

// Intercepted browser fixtures only. These are never imported by the app or persisted in PostgreSQL.
export const fixtureJobs: Job[] = [
  [
    "00000000-0000-4000-8000-000000000001",
    "Développeur Java · stage PFE",
    "Atelier Exemple (fictif)",
    "Rabat",
    "PFE",
    "Stage",
    "Software Engineering",
    ["Java", "Spring Boot", "SQL", "Docker"],
  ],
  [
    "00000000-0000-4000-8000-000000000002",
    "Analyste de données junior · exemple",
    "Organisation Démonstration (fictive)",
    "Casablanca",
    "ENTRY_LEVEL",
    "CDI",
    "Data and AI",
    ["SQL", "Power BI", "Excel"],
  ],
  [
    "00000000-0000-4000-8000-000000000003",
    "Chargé de projet · exemple de test",
    "Studio Test (fictif)",
    "Tanger",
    "FULL_TIME",
    "CDD",
    "Marketing and Sales",
    ["Project Management", "Excel"],
  ],
].map(([id, title, company, city, type, contract, category, skills]) => ({
  id: String(id),
  facts: {
    sourceId: "synthetic-visual-fixture",
    sourceRecordId: String(id),
    title: String(title),
    company: String(company),
    city: String(city),
    country: "MA",
    region: null,
    opportunityType: String(type),
    contractType: String(contract),
    workplace: null,
    originalUrl: "https://example.invalid/visual-fixture/" + id,
    canonicalUrl: "https://example.invalid/visual-fixture/" + id,
    publicationDate: null,
    deadline: null,
    education:
      "Données synthétiques : formation d’ingénieur ou parcours équivalent.",
    experience:
      "Exemple de test uniquement. Aucune expérience réelle demandée.",
    description:
      "ANNONCE FICTIVE — TEST VISUEL UNIQUEMENT.\n\nContribuez à un projet d’équipe en mettant vos compétences au service d’un produit utile. Cette description sert exclusivement à vérifier la lisibilité de l’interface.\n\nVos missions\nComprendre le besoin, proposer une solution claire et collaborer avec l’équipe. Documenter les choix et vérifier la qualité des livrables.\n\nVos compétences\nMaîtrise de Java et SQL pour le premier exemple. Docker serait un atout. Les autres exemples vérifient la présentation de compétences différentes.\n\nLes informations inconnues restent indiquées comme non précisées.",
  },
  revision: 1,
  status: "ACTIVE",
  classificationStatus: "CLASSIFIED",
  prediction: {
    category: String(category),
    score: 0.8,
    modelVersion: "synthetic-visual-fixture-not-a-trained-model",
    skills: (skills as string[]).map((name) => ({
      name,
      requirement: name === "Docker" ? "PREFERRED" : "REQUIRED",
    })),
  },
  firstCollectedAt: "2026-12-11T12:00:00Z",
  lastObservedAt: "2026-12-11T12:00:00Z",
}));
export const fixtureProfile: Profile = {
  version: 2,
  data: {
    skills: ["Java", "SQL", "Excel"],
    cities: ["Rabat", "Casablanca"],
    domains: ["Software Engineering", "Data and AI"],
    opportunityTypes: ["PFE", "ENTRY_LEVEL"],
    education:
      "Profil fictif de validation visuelle — cycle ingénieur en informatique.",
    experience:
      "Projet pédagogique fictif en équipe, sans données personnelles.",
    projects:
      "Application de démonstration et analyse de données synthétiques.",
    yearsExperience: 0,
  },
};
export const fixtureAnalytics: Analytics = {
  total: 3,
  city: [
    { name: "Rabat", count: 1 },
    { name: "Casablanca", count: 1 },
    { name: "Tanger", count: 1 },
  ],
  contract_type: [
    { name: "CDI", count: 1 },
    { name: "CDD", count: 1 },
    { name: "Stage", count: 1 },
  ],
  source_id: [{ name: "Source synthétique de test", count: 3 }],
  domains: [
    { name: "Software Engineering", count: 1 },
    { name: "Data and AI", count: 1 },
    { name: "Marketing and Sales", count: 1 },
  ],
  skills: [
    { name: "SQL", count: 2 },
    { name: "Excel", count: 2 },
    { name: "Java", count: 1 },
    { name: "Spring Boot", count: 1 },
    { name: "Docker", count: 1 },
    { name: "Power BI", count: 1 },
  ],
  period: [{ first: "2026-12-11T12:00:00Z", last: "2026-12-11T12:00:00Z" }],
  sampleNotice:
    "DONNÉES SYNTHÉTIQUES — test visuel, aucune donnée de marché réelle.",
};
export const fixtureRecommendations: Recommendation[] = fixtureJobs
  .slice(0, 2)
  .map((job, i) => ({
    job,
    score: i === 0 ? 72.5 : 81.7,
    matchedSkills: i === 0 ? ["Java", "SQL"] : ["SQL", "Excel"],
    missingSkills: i === 0 ? ["Spring Boot", "Docker"] : ["Power BI"],
    reasons: [
      i === 0
        ? "2 compétences partagées sur 4"
        : "2 compétences partagées sur 3",
      "Domaine souhaité",
      "Ville souhaitée",
      "Type d’opportunité souhaité",
    ],
    limitations: [
      "EXEMPLE FICTIF DE TEST — aucun résultat de recrutement ni évaluation de modèle.",
      "Expérience non scorée : exigences non structurées",
    ],
    engineVersion: "synthetic-visual-only",
    profileVersion: 2,
    jobRevision: 1,
  }));
export async function visualFixtureRoutes(page: Page) {
  await page.route("**/api/v1/refresh", (route) =>
    route.fulfill({ json: { refresh: null } }),
  );
  let favorites = fixtureJobs.slice(0, 1);
  await page.route("**/api/v1/jobs**", async (route) => {
    const url = new URL(route.request().url());
    const detail = fixtureJobs.find((j) => url.pathname.endsWith("/" + j.id));
    if (detail) return route.fulfill({ json: detail });
    return route.fulfill({
      json: { items: fixtureJobs, total: 3, page: 0, size: 12 },
    });
  });
  await page.route("**/api/v1/analytics", (route) =>
    route.fulfill({ json: fixtureAnalytics }),
  );
  await page.route("**/api/v1/me/profile", (route) =>
    route.fulfill({ json: fixtureProfile }),
  );
  await page.route("**/api/v1/me/recommendations", (route) =>
    route.fulfill({ json: fixtureRecommendations }),
  );
  await page.route("**/api/v1/me/skill-gaps", (route) =>
    route.fulfill({ json: { "Spring Boot": 1, Docker: 1, "Power BI": 1 } }),
  );
  await page.route("**/api/v1/me/favorites**", (route) => {
    const id = route.request().url().split("/").pop();
    if (route.request().method() === "PUT") {
      const job = fixtureJobs.find((j) => j.id === id);
      if (job && !favorites.some((j) => j.id === id)) favorites.push(job);
      return route.fulfill({ status: 200, body: "" });
    }
    if (route.request().method() === "DELETE") {
      favorites = favorites.filter((j) => j.id !== id);
      return route.fulfill({ status: 200, body: "" });
    }
    return route.fulfill({ json: favorites });
  });
  await page.route("**/api/v1/me/alerts", (route) =>
    route.fulfill({
      json: [
        {
          id: "00000000-0000-4000-8000-000000000004",
          query: "Java",
          city: "Rabat",
          unread: 1,
        },
      ],
    }),
  );
  await page.route("**/api/v1/admin/work", (route) =>
    route.fulfill({
      json: [
        {
          id: "00000000-0000-4000-8000-000000000005",
          job_id: fixtureJobs[0].id,
          title: "Travail fictif de contrôle visuel",
          state: "FAILED",
          attempts: 5,
          last_error: "SYNTHETIC_TEST_FAILURE",
        },
      ],
    }),
  );
  await page.route("**/api/v1/admin/runs", (route) =>
    route.fulfill({ json: [] }),
  );
}
