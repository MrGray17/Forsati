import { ChartNoAxesCombined } from "lucide-react";
import { type Analytics, type Group } from "../api";
import { DataState } from "../components/ui";
import { useData } from "../hooks/useData";

export function Bars({ title, items }: { title: string; items: Group[] }) {
  const max = Math.max(1, ...items.map((x) => x.count));
  return (
    <article className="panel chart">
      <h3>{title}</h3>
      {items.length ? (
        items.slice(0, 10).map((x) => (
          <div className="bar-row" key={x.name}>
            <div>
              <span>{x.name}</span>
              <strong>{x.count}</strong>
            </div>
            <div className="bar-track">
              <span style={{ width: (100 * x.count) / max + "%" }} />
            </div>
          </div>
        ))
      ) : (
        <p className="muted">Aucune donnée collectée.</p>
      )}
    </article>
  );
}

export function Market() {
  const state = useData<Analytics>("/analytics");
  return (
    <section className="wrap section">
      <div className="eyebrow">OBSERVATOIRE FORSATI</div>
      <h1 className="page-title">
        Comprenez les <em>signaux.</em>
      </h1>
      <p className="intro">
        Un regard transparent sur les opportunités que nous avons collectées.
      </p>
      <DataState {...state}>
        {state.data && (
          <>
            <div className="notice">
              <ChartNoAxesCombined size={22} />
              <p>
                {state.data.sampleNotice} Les tendances émergentes nécessitent
                un historique suffisant.
              </p>
            </div>
            <div className="stat-grid">
              <div>
                <span>Opportunités actives</span>
                <strong>{state.data.total}</strong>
              </div>
              <div>
                <span>Sources représentées</span>
                <strong>{state.data.source_id.length}</strong>
              </div>
              <div>
                <span>Début de collecte</span>
                <strong className="date-stat">
                  {state.data.period[0]?.first
                    ? new Date(state.data.period[0].first).toLocaleDateString(
                        "fr-MA",
                      )
                    : "Non disponible"}
                </strong>
              </div>
              <div>
                <span>Dernière observation</span>
                <strong className="date-stat">
                  {state.data.period[0]?.last
                    ? new Date(state.data.period[0].last).toLocaleDateString(
                        "fr-MA",
                      )
                    : "Non disponible"}
                </strong>
              </div>
            </div>
            <div className="chart-grid">
              <Bars title="Les villes observées" items={state.data.city} />
              <Bars
                title="Les domaines professionnels"
                items={state.data.domains}
              />
              <Bars
                title="Les compétences demandées"
                items={state.data.skills}
              />
              <Bars
                title="Les types de contrat"
                items={state.data.contract_type}
              />
              <Bars
                title="La couverture des sources"
                items={state.data.source_id}
              />
            </div>
          </>
        )}
      </DataState>
    </section>
  );
}
