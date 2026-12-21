import { ExternalLink } from "lucide-react";
import { useState } from "react";
import { api, type Source } from "../api";
import { DataState, Empty, Feedback } from "../components/ui";
import { useData } from "../hooks/useData";

export type Work = {
  id: string;
  job_id: string;
  title: string;
  state: string;
  attempts: number;
  last_error: string | null;
};

export function Admin() {
  const sources = useData<Source[]>("/sources");
  const work = useData<Work[]>("/admin/work");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const [selected, setSelected] = useState("");
  const [evidence, setEvidence] = useState("");
  const [expiry, setExpiry] = useState("");
  const [consent, setConsent] = useState(false);
  const perform = async (path: string, method = "POST", body?: unknown) => {
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await api(path, {
        method,
        body: body ? JSON.stringify(body) : undefined,
      });
      setNotice("Opération terminée.");
      sources.reload();
      work.reload();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  };
  return (
    <section className="wrap section">
      <div className="eyebrow">SUPERVISION</div>
      <h1 className="page-title">
        La qualité, <em>à la source.</em>
      </h1>
      <Feedback error={error} notice={notice} />
      <h2>Sources et autorisations</h2>
      <DataState {...sources}>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Source</th>
                <th>Statut</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {sources.data?.map((s) => (
                <tr key={s.id}>
                  <td>
                    <a href={s.url} target="_blank" rel="noreferrer">
                      {s.name}
                      <ExternalLink size={12} />
                    </a>
                  </td>
                  <td>
                    <span className={"tag " + (s.enabled ? "brand" : "")}>
                      {s.enabled
                        ? "Collecte activée"
                        : s.authorization_status === "RESTRICTED"
                          ? "Restreinte"
                          : "Permission à obtenir"}
                    </span>
                    <small>
                      {s.integration_status === "READY"
                        ? "Connecteur disponible"
                        : s.integration_status === "BLOCKED_POLICY"
                          ? "Accord ou flux autorisé requis"
                          : s.integration_status === "TLS_REVIEW"
                            ? "Connexion à corriger"
                            : "Intégration en préparation"}
                    </small>
                    {s.priority === "VERY_HIGH" && (
                      <small>Priorité très élevée</small>
                    )}
                    {s.integration_notes && (
                      <details>
                        <summary>Détail de l’intégration</summary>
                        <p>{s.integration_notes}</p>
                      </details>
                    )}
                  </td>
                  <td>
                    <button
                      className="text-link"
                      disabled={
                        busy ||
                        !s.enabled ||
                        !["cih", "alten", "credit-maroc", "jawb"].includes(s.id)
                      }
                      onClick={() =>
                        void perform("/admin/sources/" + s.id + "/collect")
                      }
                    >
                      Collecter
                    </button>
                    <button
                      className="text-link"
                      disabled={busy}
                      onClick={() => {
                        setSelected(s.id);
                        setConsent(false);
                      }}
                    >
                      Autorisation
                    </button>
                    {s.enabled && (
                      <button
                        className="text-link"
                        disabled={busy}
                        onClick={() =>
                          void perform("/admin/sources/" + s.id, "PUT", {
                            enabled: false,
                          })
                        }
                      >
                        Désactiver
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </DataState>
      {selected && (
        <form
          className="panel profile-form"
          onSubmit={(e) => {
            e.preventDefault();
            void perform("/admin/sources/" + selected, "PUT", {
              enabled: true,
              evidence,
              verifiedOn: new Date().toISOString().slice(0, 10),
              expiresOn: expiry,
              collectionAllowed: consent,
              storageAllowed: consent,
              intendedUseAllowed: consent,
            });
          }}
        >
          <h3>Autorisation documentée · {selected}</h3>
          <p>
            L’administrateur doit avoir vérifié les droits. Cette saisie
            consigne une preuve ; elle ne constitue pas une autorisation donnée
            par Forsati.
          </p>
          <label>
            Référence de permission et périmètre
            <textarea
              required
              minLength={21}
              maxLength={4000}
              value={evidence}
              onChange={(e) => setEvidence(e.target.value)}
            />
          </label>
          <label>
            Expiration de la validation
            <input
              type="date"
              required
              value={expiry}
              onChange={(e) => setExpiry(e.target.value)}
            />
          </label>
          <label className="checkbox">
            <input
              type="checkbox"
              required
              checked={consent}
              onChange={(e) => setConsent(e.target.checked)}
            />
            La preuve autorise la collecte automatisée, la conservation et
            l’utilisation prévue.
          </label>
          <button className="button" disabled={busy || !consent}>
            Enregistrer et activer
          </button>
        </form>
      )}
      <h2 className="section">Classification persistée</h2>
      <DataState {...work}>
        {work.data?.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Offre</th>
                  <th>État</th>
                  <th>Essais</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {work.data.map((w) => (
                  <tr key={w.id}>
                    <td>{w.title}</td>
                    <td>
                      {w.state}
                      <small>{w.last_error}</small>
                    </td>
                    <td>{w.attempts}</td>
                    <td>
                      <button
                        className="text-link"
                        disabled={busy || w.state !== "FAILED"}
                        onClick={() =>
                          void perform("/admin/jobs/" + w.job_id + "/retry")
                        }
                      >
                        Relancer
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <Empty title="Aucun travail de classification">
            Les travaux sont créés dans la même transaction que l’ingestion.
          </Empty>
        )}
      </DataState>
    </section>
  );
}
