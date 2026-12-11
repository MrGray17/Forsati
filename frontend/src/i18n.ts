export const messages = {
  fr: {
    explore: "Explorer les offres",
    market: "Le marché",
    profile: "Mon profil",
    saved: "Favoris",
    alerts: "Alertes",
    loading: "Chargement…",
  },
  en: {
    explore: "Explore jobs",
    market: "Market insights",
    profile: "My profile",
    saved: "Saved jobs",
    alerts: "Alerts",
    loading: "Loading…",
  },
} as const;
export type Locale = keyof typeof messages;
export const locale: Locale = "fr";
export const t = messages[locale];
