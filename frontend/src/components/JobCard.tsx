import { ArrowUpRight, Bookmark, MapPin } from "lucide-react";
import { type ReactNode } from "react";
import { Link } from "react-router-dom";
import { type Job } from "../api";
import { domainLabels, opportunityLabels } from "../labels";
import { useExperience } from "./Experience";

export function JobCard({
  job,
  extra,
  selected,
  onCompare,
}: {
  job: Job;
  extra?: ReactNode;
  selected?: boolean;
  onCompare?: (job: Job) => void;
}) {
  const f = job.facts;
  const { saved, pending, toggleSaved } = useExperience();
  return (
    <article className="job-card">
      <div className="company-avatar" aria-hidden="true">
        {(f.company ?? "?").slice(0, 2).toUpperCase()}
      </div>
      <div className="job-main">
        <div className="job-meta">
          <span>{f.company ?? "Entreprise non précisée"}</span>
          <span>
            {f.publicationDate
              ? new Date(f.publicationDate).toLocaleDateString("fr-MA")
              : "Date de publication inconnue"}
          </span>
        </div>
        <h3>
          <Link to={"/offres/" + job.id}>{f.title}</Link>
        </h3>
        <div className="job-meta">
          <span>
            <MapPin size={13} />
            {f.city ?? "Ville non précisée"}
          </span>
          <span>{f.contractType ?? "Contrat non précisé"}</span>
          <span>
            {f.opportunityType
              ? (opportunityLabels[f.opportunityType] ?? f.opportunityType)
              : "Type non précisé"}
          </span>
        </div>
        <div className="tags">
          {job.prediction?.category && (
            <span className="tag brand">
              {domainLabels[job.prediction.category] ?? job.prediction.category}
            </span>
          )}
          {job.prediction?.skills.slice(0, 4).map((s) => (
            <span className="tag" key={s.name}>
              {s.name}
            </span>
          ))}
          {job.classificationStatus === "UNVALIDATED" && (
            <span className="tag">Modèle non validé</span>
          )}
        </div>
        {extra}
        {onCompare && (
          <label className="job-compare">
            <input
              type="checkbox"
              checked={selected ?? false}
              onChange={() => onCompare(job)}
            />
            Comparer cette opportunité
            <span className="sr-only"> : {f.title}</span>
          </label>
        )}
      </div>
      <div className="job-actions">
        <button
          type="button"
          className={"icon bookmark" + (saved.has(job.id) ? " active" : "")}
          aria-label={
            (saved.has(job.id) ? "Retirer des favoris : " : "Enregistrer : ") +
            f.title
          }
          aria-pressed={saved.has(job.id)}
          disabled={pending.has(job.id)}
          onClick={() => void toggleSaved(job.id)}
        >
          <Bookmark size={18} />
        </button>
        <Link
          className="icon job-open"
          to={"/offres/" + job.id}
          aria-label={"Voir " + f.title}
        >
          <ArrowUpRight size={21} />
        </Link>
      </div>
    </article>
  );
}
