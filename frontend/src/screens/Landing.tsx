import { ArrowRight, ArrowUpRight, Search, ShieldCheck } from "lucide-react";
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { type Analytics, type Job, type Page } from "../api";
import { JobCard } from "../components/JobCard";
import { DataState } from "../components/ui";
import { useData } from "../hooks/useData";

export function Landing() {
  const stats = useData<Analytics>("/analytics");
  const jobs = useData<Page<Job>>("/jobs?size=3");
  const [q, setQ] = useState("");
  const navigate = useNavigate();
  return (
    <>
      <section className="editorial-hero wrap" aria-labelledby="landing-title">
        <div className="hero-kicker">
          <span className="eyebrow">CARRIÈRES & PERSPECTIVES AU MAROC</span>
          <span>L’avenir se construit, un choix à la fois.</span>
        </div>
        <div className="hero-layout">
          <div className="hero-copy">
            <h1 id="landing-title">
              <span>Le prochain</span>
              <span>chapitre</span>
              <em>de votre carrière.</em>
            </h1>
            <p>
              Découvrez les opportunités qui vous ressemblent, comprenez les
              compétences recherchées et construisez votre avenir professionnel
              au Maroc.
            </p>
            <form
              className="hero-search"
              onSubmit={(e) => {
                e.preventDefault();
                navigate("/offres?q=" + encodeURIComponent(q));
              }}
            >
              <Search size={19} />
              <input
                aria-label="Métier ou compétence"
                placeholder="Un métier, une compétence…"
                value={q}
                onChange={(e) => setQ(e.target.value)}
                maxLength={200}
              />
              <button className="button" type="submit">
                Explorer les opportunités
                <ArrowUpRight size={17} />
              </button>
            </form>
            <div className="hero-discover">
              <a className="text-link" href="#comprendre">
                Découvrir Forsati
                <ArrowRight size={15} />
              </a>
              <div className="hero-tags">
                <Link to="/offres?type=PFE">Stage PFE</Link>
                <Link to="/offres?q=junior">Premier emploi</Link>
                <Link to="/offres?domain=Data+and+AI">Data & IA</Link>
              </div>
            </div>
          </div>
          <aside className="chapter-poster" aria-label="Le manifeste Forsati">
            <div className="poster-top">
              <span>
                LE CARNET
                <br />
                DES POSSIBLES
              </span>
              <span>N° 01 / MAROC</span>
            </div>
            <p className="poster-quote">
              De l’envie
              <br />à <em>l’élan.</em>
            </p>
            <span className="poster-monogram" aria-hidden="true">
              f
            </span>
            <div className="poster-bottom">
              <span>
                VOTRE PARCOURS.
                <br />
                VOTRE PROPRE DIRECTION.
              </span>
              <ArrowUpRight size={20} />
            </div>
          </aside>
        </div>
        <div className="hero-footnote">
          <span>
            <ShieldCheck size={16} /> Des sources identifiées. Des
            correspondances expliquées.
          </span>
          <span>Un regard éclairé sur la suite</span>
        </div>
      </section>
      <section
        className="wrap section opportunities"
        aria-labelledby="opportunities-title"
      >
        <div className="section-heading">
          <div>
            <span className="section-index">01 / OUVRIR LE CHAMP</span>
            <h2 id="opportunities-title">
              Une possibilité peut
              <br />
              <em>tout changer.</em>
            </h2>
          </div>
          <Link className="text-link" to="/offres">
            Toutes les opportunités
            <ArrowUpRight size={17} />
          </Link>
        </div>
        <DataState {...jobs}>
          {jobs.data?.items.length ? (
            <div className="jobs-list">
              {jobs.data.items.map((job) => (
                <JobCard key={job.id} job={job} />
              ))}
            </div>
          ) : (
            <div className="opportunity-empty">
              <h3>
                Les belles rencontres<em>se préparent.</em>
              </h3>
              <div>
                <p>
                  Aucune opportunité publiée pour le moment. Notre sélection
                  s’enrichira avec des annonces vérifiées. En attendant, faites
                  de vos compétences un point de départ.
                </p>
                <Link className="text-link" to="/espace/profil">
                  Préparer mon profil
                  <ArrowRight size={16} />
                </Link>
              </div>
            </div>
          )}
        </DataState>
      </section>
      <section
        className="chapter-band"
        id="comprendre"
        aria-labelledby="understand-title"
      >
        <div className="wrap">
          <div className="section-heading">
            <div>
              <span className="section-index">02 / LIRE ENTRE LES LIGNES</span>
              <h2 id="understand-title">
                Voir plus loin
                <br />
                <em>qu’une annonce.</em>
              </h2>
            </div>
            <p>
              Un intitulé ne raconte pas tout. Forsati relie les opportunités,
              les compétences et vos envies pour vous aider à choisir.
            </p>
          </div>
          <div className="method-grid">
            {[
              [
                "01",
                "Rassembler, avec discernement.",
                "Des opportunités issues de sources identifiées. Les informations disponibles restent rattachées à leur annonce originale.",
              ],
              [
                "02",
                "Comprendre ce qui compte.",
                "Des compétences extraites du texte, des domaines professionnels et une lecture transparente des informations manquantes.",
              ],
              [
                "03",
                "Vous laisser choisir la suite.",
                "Des critères compréhensibles pour éclairer vos décisions. Votre parcours vous appartient, et le dernier mot aussi.",
              ],
            ].map(([number, title, body]) => (
              <article className="method-item" key={number}>
                <span>{number}</span>
                <h3>{title}</h3>
                <p>{body}</p>
                <ArrowUpRight size={20} />
              </article>
            ))}
          </div>
        </div>
      </section>
      <section className="wrap career-story" aria-labelledby="career-title">
        <div>
          <span className="section-index">03 / PARTIR DE VOUS</span>
          <h2 id="career-title">
            Votre expérience.
            <br />
            Vos envies.
            <br />
            <em>Une direction à vous.</em>
          </h2>
          <p>
            Un profil n’est pas une case dans laquelle entrer. C’est un point de
            départ pour comprendre ce qui vous rapproche d’une opportunité et ce
            que vous avez envie d’apprendre.
          </p>
          <Link className="button" to="/espace">
            Construire mon parcours
            <ArrowUpRight size={17} />
          </Link>
        </div>
        <div className="career-notes">
          <article className="career-note">
            <span>i.</span>
            <div>
              <h3>Des correspondances qui s’expliquent.</h3>
              <p>
                Compétences partagées, préférences, localisation : comprenez les
                critères derrière chaque score de compatibilité.
              </p>
              <Link className="text-link" to="/espace/recommandations">
                Explorer mes correspondances
                <ArrowRight size={15} />
              </Link>
            </div>
          </article>
          <article className="career-note">
            <span>ii.</span>
            <div>
              <h3>Des compétences pour aller plus loin.</h3>
              <p>
                Repérez ce que les offres demandent et ce que vous pourriez
                développer. Des pistes pour apprendre, sans jugement sur votre
                potentiel.
              </p>
              <Link className="text-link" to="/espace/competences">
                Découvrir mes prochains atouts
                <ArrowRight size={15} />
              </Link>
            </div>
          </article>
          <article className="career-note">
            <span>iii.</span>
            <div>
              <h3>Vos informations, sous votre contrôle.</h3>
              <p>
                Votre CV propose des pistes. Vous relisez, corrigez et confirmez
                ce qui entre dans votre profil.
              </p>
              <Link className="text-link" to="/espace/cv">
                Faire le point sur mon CV
                <ArrowRight size={15} />
              </Link>
            </div>
          </article>
        </div>
      </section>
      <section className="sample-section" aria-labelledby="sample-title">
        <div className="wrap sample-grid">
          <div>
            <span className="eyebrow">04 / PRENDRE DU RECUL</span>
            <h2 id="sample-title">
              Un regard situé.
              <br />
              Des perspectives
              <br />
              <em>concrètes.</em>
            </h2>
            <p>
              Les chiffres éclairent, à condition de savoir ce qu’ils racontent.
              Notre observatoire décrit l’échantillon collecté, sans prétendre
              représenter tout le marché marocain.
            </p>
            <Link className="text-link" to="/marche">
              Consulter l’observatoire
              <ArrowUpRight size={16} />
            </Link>
          </div>
          <div
            className="sample-stat-list"
            role="group"
            aria-label="Échantillon actuellement disponible"
          >
            <div className="sample-stat">
              <strong>
                {stats.data?.total.toLocaleString("fr-MA") ?? "—"}
              </strong>
              <span>opportunités dans l’échantillon</span>
            </div>
            <div className="sample-stat">
              <strong>{stats.data?.source_id.length ?? "—"}</strong>
              <span>sources représentées</span>
            </div>
            <div className="sample-stat">
              <strong>{stats.data?.skills.length ?? "—"}</strong>
              <span>compétences observées</span>
            </div>
            <small>
              {stats.error
                ? "Les chiffres sont momentanément indisponibles."
                : stats.data?.period[0]?.first
                  ? "Depuis le " +
                    new Date(stats.data.period[0].first).toLocaleDateString(
                      "fr-MA",
                    )
                  : "L’échantillon est en cours de constitution."}
            </small>
          </div>
        </div>
      </section>
      <section className="wrap final-invitation">
        <div className="eyebrow">LA SUITE COMMENCE PAR UN PREMIER PAS</div>
        <h2>
          Le champ<em>des possibles.</em>
        </h2>
        <p>
          Vos compétences ont une histoire.
          <br />
          Donnez-leur une nouvelle perspective.
        </p>
        <div className="actions">
          <Link className="button" to="/connexion">
            Écrire mon prochain chapitre
            <ArrowUpRight size={17} />
          </Link>
          <Link className="text-link" to="/offres">
            Commencer par explorer
            <ArrowRight size={16} />
          </Link>
        </div>
      </section>
    </>
  );
}
