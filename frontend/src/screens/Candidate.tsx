import {
  ArrowRight,
  ArrowUpRight,
  Bell,
  Bookmark,
  Check,
  Compass,
  FileText,
  Sparkles,
  Target,
  UserRound,
  X,
} from "lucide-react";
import { useEffect, useState, type FormEvent } from "react";
import { Link, NavLink, Route, Routes, useNavigate } from "react-router-dom";
import {
  api,
  blankProfile,
  skillList,
  type Job,
  type Profile,
  type ProfileData,
  type Recommendation,
} from "../api";
import { JobCard } from "../components/JobCard";
import { DataState, Empty, Feedback } from "../components/ui";
import { useData } from "../hooks/useData";
import { Bars } from "../screens/Market";

export const tabs = [
  ["", "Vue d’ensemble", Compass],
  ["profil", "Mon profil", UserRound],
  ["cv", "Analyser mon CV", FileText],
  ["recommandations", "Correspondances", Target],
  ["competences", "Compétences à développer", Sparkles],
  ["favoris", "Favoris", Bookmark],
  ["alertes", "Alertes", Bell],
] as const;

export function Candidate() {
  return (
    <div className="workspace wrap">
      <aside className="sidebar">
        <div className="eyebrow">VOTRE ESPACE</div>
        {tabs.map(([path, label, Icon]) => (
          <NavLink key={path} end to={"/espace" + (path ? "/" + path : "")}>
            <Icon size={17} />
            {label}
          </NavLink>
        ))}
      </aside>
      <div className="workspace-main">
        <Routes>
          <Route index element={<Overview />} />
          <Route path="profil" element={<ProfileEditor />} />
          <Route path="cv" element={<CvReview />} />
          <Route path="recommandations" element={<Recommendations />} />
          <Route path="competences" element={<Gaps />} />
          <Route path="favoris" element={<Saved />} />
          <Route path="alertes" element={<Alerts />} />
          <Route path="*" element={<Empty title="Page introuvable" />} />
        </Routes>
      </div>
    </div>
  );
}

export function Overview() {
  const state = useData<Profile>("/me/profile");
  return (
    <>
      <div className="eyebrow">BIENVENUE CHEZ VOUS</div>
      <h1 className="page-title">
        Un pas vers <em>la suite.</em>
      </h1>
      <DataState {...state}>
        <p className="intro">
          {state.data?.data.skills.length ?? 0} compétence(s) dans votre profil
          validé. Chaque information aide à mieux expliquer les correspondances.
        </p>
        <div className="feature-grid two">
          <Link className="feature" to="/espace/profil">
            <UserRound />
            <h3>Construire mon profil</h3>
            <p>Vos compétences, vos expériences et vos envies.</p>
            <ArrowUpRight />
          </Link>
          <Link className="feature" to="/espace/recommandations">
            <Target />
            <h3>Explorer mes correspondances</h3>
            <p>Comprendre ce qui vous rapproche d’une opportunité.</p>
            <ArrowUpRight />
          </Link>
        </div>
      </DataState>
    </>
  );
}

export function ProfileEditor() {
  const state = useData<Profile>("/me/profile");
  const [draft, setDraft] = useState<ProfileData>(blankProfile);
  const [version, setVersion] = useState(0);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [deleteConfirm, setDeleteConfirm] = useState(false);
  const navigate = useNavigate();
  useEffect(() => {
    if (state.data) {
      setDraft({ ...blankProfile, ...state.data.data });
      setVersion(state.data.version);
    }
  }, [state.data]);
  const update = (
    key: keyof ProfileData,
    value: string | string[] | number | null,
  ) => setDraft((d) => ({ ...d, [key]: value }));
  const save = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      const p = await api<Profile>("/me/profile", {
        method: "PUT",
        body: JSON.stringify({ version, data: draft, confirmed: true }),
      });
      setVersion(p.version);
      setNotice("Votre profil a été confirmé et enregistré.");
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  };
  const remove = async () => {
    try {
      await api("/me", { method: "DELETE" });
      sessionStorage.clear();
      navigate("/");
      window.location.reload();
    } catch (e) {
      setError((e as Error).message);
    }
  };
  return (
    <>
      <div className="eyebrow">VOUS GARDEZ LA MAIN</div>
      <h1 className="page-title">
        Votre <em>profil.</em>
      </h1>
      <DataState {...state}>
        <form className="profile-form" onSubmit={(e) => void save(e)}>
          <div className="form-grid">
            {[
              ["skills", "Compétences", "Java, Excel, gestion de projet"],
              ["cities", "Villes souhaitées", "Rabat, Casablanca"],
              [
                "domains",
                "Domaines souhaités",
                "Software Engineering, Finance and Accounting",
              ],
              [
                "opportunityTypes",
                "Types souhaités",
                "PFE, INTERNSHIP, FULL_TIME",
              ],
            ].map(([key, label, placeholder]) => (
              <ListField
                key={key}
                label={label}
                placeholder={placeholder}
                value={draft[key as "skills"]}
                onChange={(value) => update(key as keyof ProfileData, value)}
              />
            ))}
            <label>
              Années d’expérience
              <input
                type="number"
                min={0}
                max={60}
                value={draft.yearsExperience ?? ""}
                onChange={(e) =>
                  update(
                    "yearsExperience",
                    e.target.value === "" ? null : Number(e.target.value),
                  )
                }
              />
            </label>
          </div>
          {[
            ["education", "Formation"],
            ["experience", "Expériences"],
            ["projects", "Projets"],
          ].map(([key, label]) => (
            <label key={key}>
              {label}
              <textarea
                rows={4}
                maxLength={5000}
                value={draft[key as "education"] ?? ""}
                onChange={(e) =>
                  update(key as keyof ProfileData, e.target.value)
                }
              />
            </label>
          ))}
          <Feedback error={error} notice={notice} />
          <button className="button" disabled={busy}>
            Confirmer et enregistrer
            <Check size={17} />
          </button>
          <small>
            Version du profil : {version}. En enregistrant, vous confirmez les
            informations ci-dessus.
          </small>
        </form>
        <div className="danger-zone">
          <h3>Vos données vous appartiennent.</h3>
          <p>
            La suppression efface le compte, le profil, les favoris, les alertes
            et les sessions.
          </p>
          <label className="checkbox">
            <input
              type="checkbox"
              checked={deleteConfirm}
              onChange={(e) => setDeleteConfirm(e.target.checked)}
            />
            Je confirme la suppression définitive de mon compte.
          </label>
          <button
            className="button danger"
            disabled={!deleteConfirm}
            onClick={() => void remove()}
          >
            Supprimer mon compte
          </button>
        </div>
      </DataState>
    </>
  );
}

export function ListField({
  label,
  placeholder,
  value,
  onChange,
}: {
  label: string;
  placeholder: string;
  value: string[];
  onChange: (value: string[]) => void;
}) {
  const [text, setText] = useState(value.join(", "));
  useEffect(() => setText(value.join(", ")), [value]);
  return (
    <label>
      {label}
      <input
        aria-label={label}
        value={text}
        placeholder={placeholder}
        maxLength={1500}
        onChange={(e) => setText(e.target.value)}
        onBlur={() => onChange(skillList(text))}
      />
      <small>Séparez les éléments par des virgules.</small>
    </label>
  );
}

export function CvReview() {
  const [file, setFile] = useState<File | null>(null);
  const [consent, setConsent] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [skills, setSkills] = useState<string[] | null>(null);
  const [notice, setNotice] = useState("");
  const [confirmed, setConfirmed] = useState(false);
  const profile = useData<Profile>("/me/profile");
  const analyze = async (e: FormEvent) => {
    e.preventDefault();
    if (!file) return;
    if (file.size > 5 * 1024 * 1024) {
      setError("Le fichier dépasse 5 Mo.");
      return;
    }
    setBusy(true);
    setError("");
    const form = new FormData();
    form.append("file", file);
    form.append("consent", String(consent));
    try {
      const r = await api<{ skills: { name: string }[]; notice: string }>(
        "/me/cv",
        { method: "POST", body: form },
      );
      setSkills(r.skills.map((s) => s.name));
      setNotice(r.notice);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  };
  const save = async () => {
    if (!profile.data || !skills) return;
    try {
      await api("/me/profile", {
        method: "PUT",
        body: JSON.stringify({
          version: profile.data.version,
          data: {
            ...blankProfile,
            ...profile.data.data,
            skills: [...new Set([...profile.data.data.skills, ...skills])],
          },
          confirmed,
        }),
      });
      setNotice("Compétences confirmées et ajoutées au profil.");
      profile.reload();
      setSkills(null);
      setConfirmed(false);
    } catch (e) {
      setError((e as Error).message);
    }
  };
  return (
    <>
      <div className="eyebrow">DE VOTRE PARCOURS À VOS COMPÉTENCES</div>
      <h1 className="page-title">
        Un CV, des <em>pistes.</em>
      </h1>
      <p className="intro">
        L’analyse propose des compétences. Vous vérifiez, corrigez et confirmez
        chaque ajout au profil.
      </p>
      <form className="panel upload-form" onSubmit={(e) => void analyze(e)}>
        <FileText size={34} />
        <label>
          Votre CV au format PDF
          <input
            type="file"
            accept="application/pdf,.pdf"
            required
            onChange={(e) => {
              setFile(e.target.files?.[0] ?? null);
              setSkills(null);
            }}
          />
          <small>5 Mo maximum · 30 pages maximum · PDF non chiffré</small>
        </label>
        <label className="checkbox">
          <input
            type="checkbox"
            checked={consent}
            onChange={(e) => setConsent(e.target.checked)}
            required
          />
          J’accepte l’extraction temporaire du texte et des compétences de ce
          CV.
        </label>
        <p className="muted">
          Le PDF est traité en mémoire. Aucun fichier n’est conservé, ni
          transmis à un service d’IA externe. Pour les CV scannés, utilisez la
          saisie manuelle.
        </p>
        <button className="button" disabled={!file || !consent || busy}>
          {busy ? "Analyse en cours…" : "Analyser le document"}
          <ArrowRight size={17} />
        </button>
      </form>
      <Feedback error={error} notice={notice} />
      {skills !== null && (
        <div className="panel">
          <h2>À vous de vérifier.</h2>
          <ListField
            label="Compétences proposées"
            placeholder="Vos compétences"
            value={skills}
            onChange={setSkills}
          />
          <label className="checkbox">
            <input
              type="checkbox"
              checked={confirmed}
              onChange={(e) => setConfirmed(e.target.checked)}
            />
            J’ai corrigé et je confirme ces compétences.
          </label>
          <button
            className="button"
            disabled={!confirmed || !profile.data}
            onClick={() => void save()}
          >
            Confirmer l’ajout au profil
            <Check size={17} />
          </button>
        </div>
      )}
      <Link className="text-link" to="/espace/profil">
        Saisir mes informations manuellement
        <ArrowRight size={16} />
      </Link>
    </>
  );
}

export function Recommendations() {
  const state = useData<Recommendation[]>("/me/recommendations");
  return (
    <>
      <div className="eyebrow">LES POINTS DE RENCONTRE</div>
      <h1 className="page-title">
        Vos <em>correspondances.</em>
      </h1>
      <p className="intro">
        Un score de compatibilité avec vos préférences et compétences. Il ne
        représente pas une probabilité d’embauche. Classement des 100 annonces
        les plus récentes.
      </p>
      <DataState {...state}>
        {state.data?.length ? (
          <div className="jobs-list">
            {state.data.map((r) => (
              <JobCard
                key={r.job.id}
                job={r.job}
                extra={
                  <div className="recommendation">
                    <strong>
                      {r.score === null
                        ? "Score non disponible"
                        : r.score + " % de compatibilité"}
                    </strong>
                    <p>
                      {r.reasons.join(" · ") ||
                        "Renseignez votre profil pour obtenir des explications."}
                    </p>
                    {r.missingSkills.length > 0 && (
                      <p>À développer : {r.missingSkills.join(", ")}</p>
                    )}
                    <details>
                      <summary>Détail du calcul et limites</summary>
                      <p>{r.limitations.join(" · ")}</p>
                      <small>
                        Moteur {r.engineVersion} · Profil v{r.profileVersion} ·
                        Offre r{r.jobRevision}
                      </small>
                    </details>
                  </div>
                }
              />
            ))}
          </div>
        ) : (
          <Empty title="Pas encore de correspondance">
            Complétez votre profil. Les offres apparaîtront après une collecte
            autorisée.
          </Empty>
        )}
      </DataState>
    </>
  );
}

export function Gaps() {
  const state = useData<Record<string, number>>("/me/skill-gaps");
  return (
    <>
      <div className="eyebrow">UN CAP POUR APPRENDRE</div>
      <h1 className="page-title">
        Vos prochains <em>atouts.</em>
      </h1>
      <p className="intro">
        Compétences présentes dans les offres recommandées et absentes de votre
        profil. Une piste d’apprentissage, pas une évaluation de vos capacités.
      </p>
      <DataState {...state}>
        <Bars
          title="Compétences à explorer · nombre d’offres"
          items={Object.entries(state.data ?? {})
            .map(([name, count]) => ({ name, count }))
            .sort((a, b) => b.count - a.count)}
        />
      </DataState>
    </>
  );
}

export function Saved() {
  const state = useData<Job[]>("/me/favorites");
  const [error, setError] = useState("");
  const remove = async (id: string) => {
    try {
      await api("/me/favorites/" + id, { method: "DELETE" });
      state.reload();
    } catch (e) {
      setError((e as Error).message);
    }
  };
  return (
    <>
      <div className="eyebrow">À GARDER EN VUE</div>
      <h1 className="page-title">
        Vos <em>favoris.</em>
      </h1>
      <Feedback error={error} />
      <DataState {...state}>
        {state.data?.length ? (
          <div className="jobs-list">
            {state.data.map((j) => (
              <JobCard
                key={j.id}
                job={j}
                extra={
                  <button
                    className="text-link"
                    onClick={() => void remove(j.id)}
                  >
                    Retirer des favoris
                  </button>
                }
              />
            ))}
          </div>
        ) : (
          <Empty title="Une sélection qui vous ressemble">
            <Link to="/offres">
              Explorez les opportunités et enregistrez celles qui vous
              intéressent.
            </Link>
          </Empty>
        )}
      </DataState>
    </>
  );
}

export type Alert = {
  id: string;
  query: string;
  city: string | null;
  unread: number;
};

export function Alerts() {
  const state = useData<Alert[]>("/me/alerts");
  const [q, setQ] = useState("");
  const [city, setCity] = useState("");
  const [error, setError] = useState("");
  const [matches, setMatches] = useState<Job[] | null>(null);
  const action = async (path: string, method: string, body?: unknown) => {
    setError("");
    try {
      await api(path, {
        method,
        body: body ? JSON.stringify(body) : undefined,
      });
      state.reload();
      return true;
    } catch (e) {
      setError((e as Error).message);
      return false;
    }
  };
  const open = async (a: Alert) => {
    try {
      setMatches(await api<Job[]>("/me/alerts/" + a.id + "/jobs"));
      await action("/me/alerts/" + a.id + "/read", "POST");
    } catch (e) {
      setError((e as Error).message);
    }
  };
  return (
    <>
      <div className="eyebrow">RESTEZ À L’ÉCOUTE</div>
      <h1 className="page-title">
        Vos <em>alertes.</em>
      </h1>
      <p className="intro">
        Des alertes dans votre espace, sans e-mail. Jusqu’à 20 recherches
        suivies.
      </p>
      <form
        className="filter-bar compact"
        onSubmit={(e) => {
          e.preventDefault();
          void action("/me/alerts", "POST", { query: q, city }).then((ok) => {
            if (ok) setQ("");
          });
        }}
      >
        <label>
          Mot-clé
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            required
            maxLength={200}
          />
        </label>
        <label>
          Ville (facultatif)
          <input
            value={city}
            onChange={(e) => setCity(e.target.value)}
            maxLength={120}
          />
        </label>
        <button className="button">
          Créer l’alerte
          <Bell size={16} />
        </button>
      </form>
      <Feedback error={error} />
      <DataState {...state}>
        {state.data?.length ? (
          state.data.map((a) => (
            <div className="alert-row" key={a.id}>
              <Bell size={18} />
              <div>
                <strong>{a.query}</strong>
                <p>
                  {a.city || "Tout le Maroc"} · {a.unread} nouvelle(s) offre(s)
                </p>
              </div>
              <button className="text-link" onClick={() => void open(a)}>
                Voir
              </button>
              <button
                className="icon"
                aria-label={"Supprimer " + a.query}
                onClick={() => void action("/me/alerts/" + a.id, "DELETE")}
              >
                <X size={17} />
              </button>
            </div>
          ))
        ) : (
          <Empty title="Aucune recherche suivie">
            Créez une alerte pour retrouver les nouvelles opportunités.
          </Empty>
        )}
      </DataState>
      {matches !== null && (
        <div className="section">
          <h2>Offres correspondant à l’alerte</h2>
          {matches.length ? (
            matches.map((j) => <JobCard key={j.id} job={j} />)
          ) : (
            <Empty title="Aucune offre correspondante" />
          )}
        </div>
      )}
    </>
  );
}
