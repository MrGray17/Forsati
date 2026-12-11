import {
  ArrowRight,
  ArrowUpRight,
  Bookmark,
  ChartNoAxesCombined,
  ChevronLeft,
  ChevronRight,
  Compass,
  ExternalLink,
  MapPin,
  Search,
  ShieldCheck,
  Target,
} from "lucide-react";
import { useState, type FormEvent } from "react";
import {
  Link,
  useNavigate,
  useParams,
  useSearchParams,
} from "react-router-dom";
import { api, type Analytics, type Job, type Page } from "../api";
import { JobCard } from "../components/JobCard";
import { DataState, Empty, Feedback } from "../components/ui";
import { useData } from "../hooks/useData";

export function Landing() {
  const { data: stats } = useData<Analytics>("/analytics");
  const { data: jobs } = useData<Page<Job>>("/jobs?size=3");
  const [q, setQ] = useState("");
  const navigate = useNavigate();
  return (
    <>
      <section className="hero wrap">
        <div className="hero-copy">
          <div className="eyebrow">
            <span className="live-dot" /> UN NOUVEAU REGARD SUR VOTRE CARRIÈRE
          </div>
          <h1>
            Votre talent.
            <br />
            Votre direction.
            <br />
            <em>Votre opportunité.</em>
          </h1>
          <p>
            Explorez les opportunités au Maroc. Comprenez les compétences
            recherchées. Avancez avec une direction claire.
          </p>
          <form
            className="hero-search"
            onSubmit={(e) => {
              e.preventDefault();
              navigate("/offres?q=" + encodeURIComponent(q));
            }}
          >
            <Search size={21} />
            <input
              aria-label="Métier ou compétence"
              placeholder="Un métier, une compétence…"
              value={q}
              onChange={(e) => setQ(e.target.value)}
              maxLength={200}
            />
            <button className="button" type="submit">
              Explorer <ArrowUpRight size={18} />
            </button>
          </form>
          <div className="hero-tags">
            <span>Votre prochain pas :</span>
            {["Stage PFE", "Premier emploi", "Data & IA"].map((s, i) => (
              <Link
                key={s}
                to={
                  "/offres?" +
                  (i === 0
                    ? "type=PFE"
                    : "q=" + encodeURIComponent(i === 1 ? "junior" : "data"))
                }
              >
                {s}
                <ArrowUpRight size={12} />
              </Link>
            ))}
          </div>
        </div>
        <div
          className="hero-art"
          aria-label="De vos compétences vers vos possibilités"
        >
          <div className="art-grid" />
          <div className="art-orbit orbit-one" />
          <div className="art-orbit orbit-two" />
          <div className="north-label">UNE CARRIÈRE QUI VOUS RESSEMBLE</div>
          <div className="path-line" />
          <div className="art-marker marker-start">
            <span />
            Votre point de départ
          </div>
          <div className="art-center">
            <span className="compass-mark">↗</span>
            <h2>
              Tracez votre
              <br />
              <em>propre voie.</em>
            </h2>
          </div>
          <div className="art-label">
            <Target size={19} />
            <div>
              <strong>Des choix éclairés</strong>
              <span>Compétences. Perspectives. Possibilités.</span>
            </div>
          </div>
          <div className="art-coordinate">
            34.2610° N &nbsp; 6.5802° W <span>MAROC</span>
          </div>
        </div>
      </section>
      <section className="proof-strip">
        <div className="wrap proof-inner">
          <p>
            <ShieldCheck size={20} /> Des sources identifiées.
            <br />
            <strong>Des décisions mieux informées.</strong>
          </p>
          <div>
            <strong>{stats ? stats.total.toLocaleString("fr-MA") : "—"}</strong>
            <span>opportunités dans l’échantillon</span>
          </div>
          <div>
            <strong>{stats ? stats.source_id.length : "—"}</strong>
            <span>sources avec des offres collectées</span>
          </div>
          <div>
            <strong>100 %</strong>
            <span>des scores expliqués par leurs critères</span>
          </div>
        </div>
      </section>
      <section className="wrap section">
        <div className="section-heading">
          <div>
            <div className="eyebrow">BIEN PLUS QU’UNE RECHERCHE</div>
            <h2>Donnez du sens à la suite.</h2>
          </div>
          <p>
            Les bons outils pour passer
            <br />
            de la recherche à la décision.
          </p>
        </div>
        <div className="feature-grid">
          {[
            [
              Compass,
              "01",
              "Explorez les possibilités",
              "Des offres filtrées par ville et type d’opportunité, avec un accès direct à leur source.",
              "/offres",
            ],
            [
              Target,
              "02",
              "Faites le lien avec votre profil",
              "Un score de compatibilité expliqué, des compétences partagées et celles à développer.",
              "/espace/recommandations",
            ],
            [
              ChartNoAxesCombined,
              "03",
              "Lisez les signaux du marché",
              "Les métiers, villes et compétences observés dans notre échantillon de données.",
              "/marche",
            ],
          ].map(([Icon, n, title, body, to]) => {
            const I = Icon as typeof Compass;
            return (
              <Link className="feature" key={String(n)} to={String(to)}>
                <div className="feature-top">
                  <I size={25} strokeWidth={1.4} />
                  <span>{String(n)}</span>
                </div>
                <h3>{String(title)}</h3>
                <p>{String(body)}</p>
                <ArrowUpRight size={21} />
              </Link>
            );
          })}
        </div>
      </section>
      <section className="wrap section opportunities">
        <div className="section-heading">
          <div>
            <div className="eyebrow">LE PROCHAIN CHAPITRE</div>
            <h2>À vous de trouver la suite.</h2>
          </div>
          <Link className="text-link" to="/offres">
            Toutes les opportunités <ArrowRight size={17} />
          </Link>
        </div>
        {jobs?.items.length ? (
          <div className="jobs-list">
            {jobs.items.map((job) => (
              <JobCard key={job.id} job={job} />
            ))}
          </div>
        ) : (
          <Empty title="Les premières opportunités se préparent">
            La collecte débutera après validation des autorisations des sources.
            Aucune annonce fictive n’est affichée.
          </Empty>
        )}
      </section>
      <section className="cta wrap">
        <div>
          <div className="eyebrow">VOTRE PARCOURS EST UNIQUE</div>
          <h2>
            Faites de vos compétences
            <br />
            un point de départ.
          </h2>
          <p>Créez votre profil pour explorer les correspondances.</p>
        </div>
        <Link className="button light" to="/connexion">
          Construire mon profil <ArrowUpRight size={18} />
        </Link>
      </section>
    </>
  );
}

export function Explorer() {
  const [params, setParams] = useSearchParams();
  const [q, setQ] = useState(params.get("q") ?? "");
  const [city, setCity] = useState(params.get("city") ?? "");
  const [type, setType] = useState(params.get("type") ?? "");
  const page = Number(params.get("page") ?? 0);
  const query = new URLSearchParams({
    q: params.get("q") ?? "",
    city: params.get("city") ?? "",
    type: params.get("type") ?? "",
    page: String(Number.isFinite(page) ? page : 0),
    size: "12",
  });
  const state = useData<Page<Job>>("/jobs?" + query);
  const { data: stats } = useData<Analytics>("/analytics");
  const search = (e: FormEvent) => {
    e.preventDefault();
    setParams({ q, city, type, page: "0" });
  };
  return (
    <section className="wrap section">
      <div className="eyebrow">LES POSSIBILITÉS SONT DEVANT VOUS</div>
      <h1 className="page-title">
        Trouvez votre prochain <em>élan.</em>
      </h1>
      <p className="intro">
        Explorez les offres et retrouvez les informations à leur source.
      </p>
      <form className="filter-bar" onSubmit={search}>
        <label>
          <span>Rechercher</span>
          <div className="input-icon">
            <Search size={17} />
            <input
              placeholder="Métier ou entreprise"
              value={q}
              onChange={(e) => setQ(e.target.value)}
              maxLength={200}
            />
          </div>
        </label>
        <label>
          <span>Ville</span>
          <select value={city} onChange={(e) => setCity(e.target.value)}>
            <option value="">Tout le Maroc</option>
            {(stats?.city ?? [])
              .filter((x) => x.name !== "Inconnu")
              .map((x) => (
                <option key={x.name}>{x.name}</option>
              ))}
          </select>
        </label>
        <label>
          <span>Opportunité</span>
          <select value={type} onChange={(e) => setType(e.target.value)}>
            <option value="">Tous les types</option>
            {[
              "FULL_TIME",
              "PART_TIME",
              "INTERNSHIP",
              "PFA",
              "PFE",
              "ENTRY_LEVEL",
              "EXPERIENCED",
            ].map((x) => (
              <option key={x}>{x}</option>
            ))}
          </select>
        </label>
        <button className="button">
          Rechercher <ArrowRight size={16} />
        </button>
      </form>
      <div className="results-heading">
        <span>{state.data?.total ?? "—"} opportunité(s)</span>
        <span>Les plus récemment collectées</span>
      </div>
      <DataState {...state}>
        {state.data?.items.length ? (
          <div className="jobs-list">
            {state.data.items.map((job) => (
              <JobCard key={job.id} job={job} />
            ))}
          </div>
        ) : (
          <Empty title="Aucune opportunité pour le moment">
            Essayez d’autres critères. Les sources non autorisées restent
            désactivées.
          </Empty>
        )}
      </DataState>
      {state.data && state.data.total > 12 && (
        <div className="pagination">
          <button
            className="button secondary"
            disabled={page <= 0}
            onClick={() =>
              setParams({
                ...Object.fromEntries(params),
                page: String(page - 1),
              })
            }
          >
            <ChevronLeft size={16} />
            Précédent
          </button>
          <span>Page {page + 1}</span>
          <button
            className="button secondary"
            disabled={(page + 1) * 12 >= state.data.total}
            onClick={() =>
              setParams({
                ...Object.fromEntries(params),
                page: String(page + 1),
              })
            }
          >
            Suivant
            <ChevronRight size={16} />
          </button>
        </div>
      )}
    </section>
  );
}

export function JobDetail() {
  const { id } = useParams();
  const state = useData<Job>("/jobs/" + id);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const save = async () => {
    try {
      await api("/me/favorites/" + id, { method: "PUT" });
      setNotice("Opportunité ajoutée aux favoris.");
    } catch (e) {
      setError((e as Error).message);
    }
  };
  return (
    <section className="wrap section narrow">
      <Link className="text-link" to="/offres">
        <ChevronLeft size={16} />
        Toutes les offres
      </Link>
      <DataState {...state}>
        {state.data && (
          <>
            <div className="detail-header">
              <span className="eyebrow">
                {state.data.facts.company ?? "Entreprise non précisée"}
              </span>
              <h1 className="page-title">{state.data.facts.title}</h1>
              <p className="job-meta">
                <MapPin size={16} />
                {state.data.facts.city ?? "Ville inconnue"} ·{" "}
                {state.data.facts.contractType ?? "Contrat inconnu"}
              </p>
              <div className="actions">
                <a
                  className="button"
                  href={state.data.facts.originalUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  Consulter et postuler à la source <ExternalLink size={16} />
                </a>
                <button
                  className="button secondary"
                  onClick={() => void save()}
                >
                  <Bookmark size={16} />
                  Enregistrer
                </button>
              </div>
              <Feedback error={error} notice={notice} />
            </div>
            <div className="detail-columns">
              <article>
                <h2>À propos de cette opportunité</h2>
                <p className="description">
                  {state.data.facts.description ??
                    "La description n’est pas disponible ici. Consultez l’annonce originale pour les informations complètes."}
                </p>
                {state.data.facts.education && (
                  <>
                    <h3>Formation</h3>
                    <p>{state.data.facts.education}</p>
                  </>
                )}
                {state.data.facts.experience && (
                  <>
                    <h3>Expérience</h3>
                    <p>{state.data.facts.experience}</p>
                  </>
                )}
              </article>
              <aside className="detail-aside">
                <h3>Lecture des compétences</h3>
                <div className="tags">
                  {state.data.prediction?.skills.map((s) => (
                    <span key={s.name} className="tag" title={s.requirement}>
                      {s.name}
                    </span>
                  ))}
                </div>
                {!state.data.prediction?.skills.length && (
                  <p>Compétences non disponibles.</p>
                )}
                <h3>Classification automatique</h3>
                <p>
                  {state.data.prediction?.category ??
                    "Aucune prédiction validée"}
                </p>
                <small>
                  Statut : {state.data.classificationStatus}
                  <br />
                  Modèle :{" "}
                  {state.data.prediction?.modelVersion ?? "Non disponible"}
                  <br />
                  Révision : {state.data.revision}
                </small>
                <hr />
                <small>
                  Collectée le{" "}
                  {new Date(state.data.firstCollectedAt).toLocaleDateString(
                    "fr-MA",
                  )}
                  <br />
                  Source : {state.data.facts.sourceId}
                  <br />
                  Date limite : {state.data.facts.deadline ?? "Non précisée"}
                </small>
              </aside>
            </div>
          </>
        )}
      </DataState>
    </section>
  );
}
