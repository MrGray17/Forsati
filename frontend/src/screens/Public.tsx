import {
  ArrowRight,
  Bookmark,
  ChevronLeft,
  ChevronRight,
  ExternalLink,
  MapPin,
  Search,
} from "lucide-react";
import { useState, type FormEvent } from "react";
import { Link, useParams, useSearchParams } from "react-router-dom";
import { type Analytics, type Job, type Page } from "../api";
import { Dialog } from "../components/Dialog";
import { useExperience } from "../components/Experience";
import { JobCard } from "../components/JobCard";
import { RefreshOffers } from "../components/RefreshOffers";
import { DataState, Empty } from "../components/ui";
import { useData } from "../hooks/useData";
import { domainLabels, opportunityLabels } from "../labels";

export function Explorer() {
  const [params, setParams] = useSearchParams();
  const [q, setQ] = useState(params.get("q") ?? "");
  const [city, setCity] = useState(params.get("city") ?? "");
  const [type, setType] = useState(params.get("type") ?? "");
  const [domain, setDomain] = useState(params.get("domain") ?? "");
  const [contract, setContract] = useState(params.get("contract") ?? "");
  const [selected, setSelected] = useState<Job[]>([]);
  const [comparisonOpen, setComparisonOpen] = useState(false);
  const { notify } = useExperience();
  const compare = (job: Job) => {
    if (selected.some((x) => x.id === job.id))
      setSelected((old) => old.filter((x) => x.id !== job.id));
    else if (selected.length < 3) setSelected((old) => [...old, job]);
    else notify("Vous pouvez comparer jusqu’à trois opportunités.", "error");
  };
  const page = Number(params.get("page") ?? 0);
  const query = new URLSearchParams({
    q: params.get("q") ?? "",
    city: params.get("city") ?? "",
    type: params.get("type") ?? "",
    domain: params.get("domain") ?? "",
    contract: params.get("contract") ?? "",
    page: String(Number.isFinite(page) ? page : 0),
    size: "12",
  });
  const state = useData<Page<Job>>("/jobs?" + query);
  const analytics = useData<Analytics>("/analytics");
  const stats = analytics.data;
  const search = (e: FormEvent) => {
    e.preventDefault();
    setParams({ q, city, type, domain, contract, page: "0" });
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
      <RefreshOffers
        onComplete={() => {
          state.reload();
          analytics.reload();
        }}
      />
      <form className="discovery-filter" onSubmit={search}>
        <div className="filter-bar">
          <label>
            <span>Rechercher</span>
            <div className="input-icon">
              <Search size={17} />
              <input
                placeholder="Métier, compétence ou entreprise"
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
                <option key={x} value={x}>
                  {opportunityLabels[x] ?? x}
                </option>
              ))}
            </select>
          </label>
          <button className="button">
            Rechercher <ArrowRight size={16} />
          </button>
        </div>
        <div className="filter-secondary">
          <label>
            Domaine
            <select value={domain} onChange={(e) => setDomain(e.target.value)}>
              <option value="">Tous les domaines</option>
              {(stats?.domains ?? [])
                .filter((x) => x.name !== "Non classé")
                .map((x) => (
                  <option key={x.name} value={x.name}>
                    {domainLabels[x.name] ?? x.name}
                  </option>
                ))}
            </select>
          </label>
          <label>
            Contrat
            <select
              value={contract}
              onChange={(e) => setContract(e.target.value)}
            >
              <option value="">Tous les contrats</option>
              {(stats?.contract_type ?? [])
                .filter((x) => x.name !== "Inconnu")
                .map((x) => (
                  <option key={x.name}>{x.name}</option>
                ))}
            </select>
          </label>
          <button
            className="text-link reset"
            type="button"
            onClick={() => {
              setQ("");
              setCity("");
              setType("");
              setDomain("");
              setContract("");
              setParams({});
            }}
          >
            Réinitialiser les filtres
          </button>
        </div>
      </form>
      <div className="results-heading">
        <h2 className="sr-only">Résultats de la recherche</h2>
        <span>{state.data?.total ?? "—"} opportunité(s)</span>
        <span>Les plus récemment collectées</span>
      </div>
      <DataState {...state}>
        {state.data?.items.length ? (
          <div className="jobs-list">
            {state.data.items.map((job) => (
              <JobCard
                key={job.id}
                job={job}
                selected={selected.some((x) => x.id === job.id)}
                onCompare={compare}
              />
            ))}
          </div>
        ) : (
          <Empty title="Aucune opportunité pour le moment">
            Essayez d’autres critères ou revenez bientôt. Notre sélection
            s’enrichira avec des annonces vérifiées.
          </Empty>
        )}
      </DataState>
      {selected.length > 0 && (
        <div className="comparison-tray">
          <div>
            <strong>
              {selected.length} opportunité{selected.length > 1 ? "s" : ""}{" "}
              sélectionnée{selected.length > 1 ? "s" : ""}
            </strong>
            <button className="text-link" onClick={() => setSelected([])}>
              Effacer
            </button>
          </div>
          <button
            className="button"
            disabled={selected.length < 2}
            onClick={() => setComparisonOpen(true)}
          >
            Comparer
            <ArrowRight size={16} />
          </button>
        </div>
      )}
      <Dialog
        open={comparisonOpen}
        title="Mettre les possibilités en perspective"
        onClose={() => setComparisonOpen(false)}
      >
        <p className="muted">
          Comparez les informations disponibles, puis retrouvez chaque annonce à
          sa source. Une information non précisée reste inconnue.
        </p>
        <div className="table-wrap">
          <table className="comparison-table">
            <caption className="sr-only">
              Comparaison de {selected.length} opportunités sélectionnées
            </caption>
            <thead>
              <tr>
                <th scope="col">Vos critères</th>
                {selected.map((j) => (
                  <th scope="col" key={j.id}>
                    <Link to={"/offres/" + j.id}>{j.facts.title}</Link>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {[
                ["Entreprise", (j: Job) => j.facts.company],
                ["Ville", (j: Job) => j.facts.city],
                ["Contrat", (j: Job) => j.facts.contractType],
                [
                  "Opportunité",
                  (j: Job) =>
                    j.facts.opportunityType
                      ? (opportunityLabels[j.facts.opportunityType] ??
                        j.facts.opportunityType)
                      : null,
                ],
                [
                  "Domaine",
                  (j: Job) =>
                    j.prediction?.category
                      ? (domainLabels[j.prediction.category] ??
                        j.prediction.category)
                      : null,
                ],
              ].map(([name, value]) => (
                <tr key={String(name)}>
                  <th scope="row">{String(name)}</th>
                  {selected.map((j) => (
                    <td key={j.id}>
                      {(value as (job: Job) => string | null | undefined)(j) ??
                        "Non précisé"}
                    </td>
                  ))}
                </tr>
              ))}
              <tr>
                <th scope="row">Compétences</th>
                {selected.map((j) => (
                  <td key={j.id}>
                    <div className="tags">
                      {j.prediction?.skills.length
                        ? j.prediction.skills.map((s) => (
                            <span className="tag" key={s.name}>
                              {s.name}
                            </span>
                          ))
                        : "Non précisées"}
                    </div>
                  </td>
                ))}
              </tr>
              <tr>
                <th scope="row">Annonce originale</th>
                {selected.map((j) => (
                  <td key={j.id}>
                    <a
                      className="text-link"
                      target="_blank"
                      rel="noopener noreferrer"
                      href={j.facts.originalUrl}
                    >
                      Consulter
                      <ExternalLink size={14} />
                    </a>
                  </td>
                ))}
              </tr>
            </tbody>
          </table>
        </div>
      </Dialog>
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
  const { saved, pending, toggleSaved } = useExperience();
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
                  onClick={() => id && void toggleSaved(id)}
                  disabled={id ? pending.has(id) : true}
                  aria-pressed={id ? saved.has(id) : false}
                >
                  <Bookmark size={16} />
                  {id && saved.has(id) ? "Enregistrée" : "Enregistrer"}
                </button>
              </div>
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
