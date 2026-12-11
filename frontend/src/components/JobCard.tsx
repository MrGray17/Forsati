import { ArrowUpRight, MapPin } from "lucide-react";
import { type ReactNode } from "react";
import { Link } from "react-router-dom";
import { type Job } from "../api";

export function JobCard({ job, extra }: { job: Job; extra?: ReactNode }) {
  const f = job.facts;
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
          <span>{f.opportunityType ?? "Type non précisé"}</span>
        </div>
        <div className="tags">
          {job.prediction?.category && (
            <span className="tag emerald">{job.prediction.category}</span>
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
      </div>
      <Link
        className="icon job-open"
        to={"/offres/" + job.id}
        aria-label={"Voir " + f.title}
      >
        <ArrowUpRight size={21} />
      </Link>
    </article>
  );
}
