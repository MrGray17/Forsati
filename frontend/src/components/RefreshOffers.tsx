import { RefreshCw } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { api, getSession } from "../api";
import { useExperience } from "./Experience";

export type RefreshView = {
  id: string;
  state: "QUEUED" | "RUNNING" | "FINISHED" | "PARTIAL" | "FAILED";
  sources: string[];
  results: { sourceId: string; state: string }[];
  currentSource: string | null;
  finishedAt: string | null;
  nextAllowedAt: string;
  availableJobs: number;
};
type Ticket = { refresh: RefreshView; started: boolean };
const sourceNames: Record<string, string> = {
  cih: "CIH Bank",
  "credit-maroc": "Crédit du Maroc",
  jawb: "Jawb",
};
const date = (value: string) =>
  new Intl.DateTimeFormat("fr-MA", {
    timeZone: "Africa/Casablanca",
    dateStyle: "short",
    timeStyle: "short",
  }).format(new Date(value));
const active = (value: RefreshView | null) =>
  value?.state === "QUEUED" || value?.state === "RUNNING";

export function RefreshOffers({ onComplete }: { onComplete: () => void }) {
  const [refresh, setRefresh] = useState<RefreshView | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const completed = useRef(new Set<string>());
  const requestSerial = useRef(0);
  const completeCallback = useRef(onComplete);
  const { notify } = useExperience();
  const location = useLocation();
  const navigate = useNavigate();
  useEffect(() => {
    completeCallback.current = onComplete;
  }, [onComplete]);
  useEffect(() => {
    const controller = new AbortController();
    const serial = requestSerial.current;
    api<{ refresh: RefreshView | null }>("/refresh", {
      signal: controller.signal,
    })
      .then((value) => {
        if (!controller.signal.aborted && requestSerial.current === serial)
          setRefresh(value.refresh);
      })
      .catch(() => {}); // Search remains usable if the independent refresh-status request fails.
    return () => controller.abort();
  }, []);

  const running = active(refresh);
  const id = refresh?.id;
  useEffect(() => {
    if (!running || !id) return;
    let live = true,
      failures = 0;
    let timer: ReturnType<typeof setTimeout>;
    const controller = new AbortController();
    const poll = async () => {
      try {
        const value = await api<RefreshView>("/refresh/" + id, {
          signal: controller.signal,
        });
        if (!live) return;
        failures = 0;
        setError("");
        setRefresh(value);
        if (!active(value)) {
          if (!completed.current.has(value.id)) {
            completed.current.add(value.id);
            completeCallback.current();
            notify(
              value.state === "FINISHED"
                ? "La liste des offres a été actualisée."
                : value.state === "PARTIAL"
                  ? "Actualisation partielle. Les annonces disponibles ont été rechargées."
                  : "La collecte n’a pas abouti. Les annonces déjà présentes restent disponibles.",
              value.state === "FINISHED" ? "success" : "error",
            );
          }
          return;
        }
      } catch (failure) {
        if (!live) return;
        failures++;
        setError(
          (failure as Error).message + " Le suivi reprendra automatiquement.",
        );
      }
      if (live)
        timer = setTimeout(
          () => void poll(),
          Math.min(15000, 2000 * 2 ** Math.min(failures, 3)),
        );
    };
    timer = setTimeout(() => void poll(), 1000);
    return () => {
      live = false;
      clearTimeout(timer);
      controller.abort();
    };
  }, [id, running, notify]);

  const request = async () => {
    if (submitting || running) return;
    if (!getSession()) {
      notify("Connectez-vous pour actualiser les offres.", "error");
      navigate("/connexion", {
        state: { from: location.pathname + location.search },
      });
      return;
    }
    setSubmitting(true);
    requestSerial.current++;
    setError("");
    try {
      const ticket = await api<Ticket>("/refresh", { method: "POST" });
      setRefresh(ticket.refresh);
      if (!active(ticket.refresh)) {
        completeCallback.current();
        notify(
          (ticket.refresh.state === "FINISHED"
            ? "Ces offres ont été vérifiées récemment. "
            : "Une tentative a eu lieu récemment. ") +
            "Nouvelle collecte possible après le " +
            date(ticket.refresh.nextAllowedAt) +
            ".",
          ticket.refresh.state === "FINISHED" ? "success" : "error",
        );
      }
    } catch (failure) {
      setError((failure as Error).message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="refresh-offers">
      <div className="refresh-copy">
        <p
          role="status"
          aria-label="Suivi de l’actualisation"
          aria-live="polite"
        >
          {running ? (
            <>
              {refresh?.state === "QUEUED"
                ? "Actualisation en attente…"
                : "Collecte en cours…"}{" "}
              {refresh?.results.length ?? 0}/{refresh?.sources.length ?? 0}{" "}
              sources traitées.
              {refresh?.currentSource &&
                " " +
                  (sourceNames[refresh.currentSource] ?? refresh.currentSource)}
            </>
          ) : refresh?.finishedAt ? (
            <>
              {refresh.state === "FINISHED"
                ? "Dernière actualisation : "
                : "Dernière tentative : "}
              {date(refresh.finishedAt)}
              {refresh.state === "PARTIAL" &&
                " · Certaines sources n’ont pas répondu."}
              {refresh.state === "FAILED" && " · La collecte n’a pas abouti."}
            </>
          ) : (
            "Récupérez les dernières annonces des sources actives."
          )}
        </p>
        <small>Les dates de publication restent celles des sources.</small>
        {error && (
          <p className="refresh-error" role="alert">
            {error}
          </p>
        )}
      </div>
      <button
        type="button"
        className={
          "button secondary" + (running || submitting ? " is-refreshing" : "")
        }
        onClick={() => void request()}
        disabled={running || submitting}
      >
        <RefreshCw size={16} aria-hidden="true" />
        {running || submitting
          ? "Actualisation en cours…"
          : "Actualiser les offres"}
      </button>
    </div>
  );
}
