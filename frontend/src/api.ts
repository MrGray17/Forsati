export type Skill = { name: string; requirement: string };
export type Job = {
  id: string;
  facts: {
    sourceId: string;
    sourceRecordId: string;
    title: string;
    company: string | null;
    description: string | null;
    city: string | null;
    country: string | null;
    region: string | null;
    originalUrl: string;
    canonicalUrl: string;
    opportunityType: string | null;
    contractType: string | null;
    workplace: string | null;
    publicationDate: string | null;
    deadline: string | null;
    education: string | null;
    experience: string | null;
  };
  revision: number;
  status: string;
  classificationStatus: string;
  prediction: {
    category: string | null;
    score: number | null;
    modelVersion: string;
    skills: Skill[];
  } | null;
  firstCollectedAt: string;
  lastObservedAt: string;
};
export type Page<T> = { items: T[]; total: number; page: number; size: number };
export type ProfileData = {
  skills: string[];
  cities: string[];
  domains: string[];
  opportunityTypes: string[];
  education: string;
  experience: string;
  projects: string;
  yearsExperience: number | null;
};
export type Profile = { version: number; data: ProfileData };
export type Recommendation = {
  job: Job;
  score: number | null;
  matchedSkills: string[];
  missingSkills: string[];
  reasons: string[];
  limitations: string[];
  profileVersion: number;
  jobRevision: number;
  engineVersion: string;
};
export type Source = {
  id: string;
  name: string;
  url: string;
  enabled: boolean;
  authorization_status: string;
  verified_on: string | null;
  integration_status?: string;
  integration_notes?: string | null;
  priority?: string;
};
export type Group = { name: string; count: number };
export type Analytics = {
  total: number;
  city: Group[];
  contract_type: Group[];
  source_id: Group[];
  domains: Group[];
  skills: Group[];
  period: { first: string | null; last: string | null }[];
  sampleNotice: string;
};
export type Session = { token: string; id: string; role: string };
export function getSession(): Session | null {
  try {
    return JSON.parse(
      sessionStorage.getItem("forsati-session") ?? "null",
    ) as Session | null;
  } catch {
    return null;
  }
}
export class ApiError extends Error {
  constructor(
    public status: number,
    public code: string,
  ) {
    super(
      code === "NO_ACTIVE_SOURCES"
        ? "Aucune source de collecte n’est actuellement activée."
        : status === 401
          ? "Connectez-vous pour continuer."
          : status === 409
            ? "Ces informations ont changé ou ce compte existe déjà. Rechargez puis réessayez."
            : status === 429
              ? "Trop de tentatives. Réessayez dans une minute."
              : status === 400
                ? "Vérifiez les informations saisies."
                : "Le service est momentanément indisponible. Réessayez.",
    );
  }
}
export async function api<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const headers = new Headers(options.headers);
  const session = getSession();
  if (session) headers.set("Authorization", "Bearer " + session.token);
  if (options.body && !(options.body instanceof FormData))
    headers.set("Content-Type", "application/json");
  let response: Response;
  try {
    response = await fetch("/api/v1" + path, { ...options, headers });
  } catch {
    throw new ApiError(0, "NETWORK");
  }
  if (!response.ok) {
    const value = (await response
      .json()
      .catch(() => ({ code: "HTTP_ERROR" }))) as { code: string };
    throw new ApiError(response.status, value.code);
  }
  const text = await response.text();
  return (text ? JSON.parse(text) : undefined) as T;
}
export function skillList(value: string): string[] {
  return [
    ...new Set(
      value
        .split(",")
        .map((s) => s.trim())
        .filter(Boolean),
    ),
  ];
}
export const blankProfile: ProfileData = {
  skills: [],
  cities: [],
  domains: [],
  opportunityTypes: [],
  education: "",
  experience: "",
  projects: "",
  yearsExperience: null,
};
