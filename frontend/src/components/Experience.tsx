import { Check, X } from "lucide-react";
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
  type ReactNode,
} from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { api, type Job, type Session } from "../api";

type Toast = { id: number; message: string; tone: "success" | "error" };
type Experience = {
  saved: Set<string>;
  pending: Set<string>;
  toggleSaved: (id: string) => Promise<void>;
  notify: (message: string, tone?: Toast["tone"]) => void;
};
const Context = createContext<Experience | null>(null);
export function useExperience() {
  const context = useContext(Context);
  if (!context) throw Error("ExperienceProvider missing");
  return context;
}
export function ExperienceProvider({
  session,
  children,
}: {
  session: Session | null;
  children: ReactNode;
}) {
  const [saved, setSaved] = useState<Set<string>>(new Set());
  const [pending, setPending] = useState<Set<string>>(new Set());
  const [toasts, setToasts] = useState<Toast[]>([]);
  const timers = useRef(new Set<ReturnType<typeof setTimeout>>());
  const counter = useRef(0);
  const navigate = useNavigate();
  const location = useLocation();
  const userId = session?.id;
  useEffect(() => {
    let live = true;
    setSaved(new Set());
    if (userId)
      api<Job[]>("/me/favorites")
        .then((jobs) => {
          if (live) setSaved(new Set(jobs.map((j) => j.id)));
        })
        .catch(() => {});
    return () => {
      live = false;
    };
  }, [userId]);
  useEffect(
    () => () => {
      timers.current.forEach(clearTimeout);
    },
    [],
  );
  const notify = useCallback(
    (message: string, tone: Toast["tone"] = "success") => {
      const id = ++counter.current;
      setToasts((old) => [...old.slice(-2), { id, message, tone }]);
      const timer = setTimeout(() => {
        setToasts((old) => old.filter((t) => t.id !== id));
        timers.current.delete(timer);
      }, 5500);
      timers.current.add(timer);
    },
    [],
  );
  const toggleSaved = async (id: string) => {
    if (!session) {
      notify("Connectez-vous pour garder cette opportunité en vue.", "error");
      navigate("/connexion", {
        state: { from: location.pathname + location.search },
      });
      return;
    }
    const wasSaved = saved.has(id);
    setPending((old) => new Set(old).add(id));
    try {
      await api("/me/favorites/" + id, { method: wasSaved ? "DELETE" : "PUT" });
      setSaved((old) => {
        const next = new Set(old);
        if (wasSaved) next.delete(id);
        else next.add(id);
        return next;
      });
      notify(
        wasSaved
          ? "Opportunité retirée de vos favoris."
          : "Opportunité enregistrée. Retrouvez-la dans vos favoris.",
      );
    } catch (error) {
      notify((error as Error).message, "error");
    } finally {
      setPending((old) => {
        const next = new Set(old);
        next.delete(id);
        return next;
      });
    }
  };
  return (
    <Context.Provider value={{ saved, pending, toggleSaved, notify }}>
      {children}
      <div className="toast-stack">
        {toasts.map((toast) => (
          <div
            key={toast.id}
            className={"toast " + toast.tone}
            role={toast.tone === "error" ? "alert" : "status"}
          >
            {toast.tone === "success" && <Check size={17} />}
            <span>{toast.message}</span>
            <button
              className="icon"
              aria-label="Fermer la notification"
              onClick={() =>
                setToasts((old) => old.filter((t) => t.id !== toast.id))
              }
            >
              <X size={15} />
            </button>
          </div>
        ))}
      </div>
    </Context.Provider>
  );
}
