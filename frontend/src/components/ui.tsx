import { ArrowRight, Check, Compass, RefreshCw } from "lucide-react";
import { type ReactNode } from "react";
import { Link } from "react-router-dom";
import { t } from "../i18n";

export function Feedback({
  error,
  notice,
}: {
  error?: string;
  notice?: string;
}) {
  return (
    <>
      {error && (
        <div className="feedback error" role="alert">
          {error}
        </div>
      )}
      {notice && (
        <div className="feedback success" role="status">
          <Check size={17} />
          {notice}
        </div>
      )}
    </>
  );
}

export function Empty({
  title,
  children,
}: {
  title: string;
  children?: ReactNode;
}) {
  return (
    <div className="empty">
      <Compass size={32} strokeWidth={1.3} />
      <h3>{title}</h3>
      <p>{children}</p>
    </div>
  );
}

export function Loading() {
  return (
    <div className="loading" role="status">
      <RefreshCw className="spin" size={18} />
      {t.loading}
    </div>
  );
}

export function DataState({
  loading,
  error,
  reload,
  children,
}: {
  loading: boolean;
  error: string;
  reload: () => void;
  children: ReactNode;
}) {
  return loading ? (
    <Loading />
  ) : error ? (
    <div className="empty">
      <Feedback error={error} />
      <button className="button secondary" onClick={reload}>
        Réessayer
      </button>
    </div>
  ) : (
    <>{children}</>
  );
}

export function SignIn() {
  return (
    <Empty title="Votre espace vous attend">
      <Link className="button" to="/connexion">
        Se connecter <ArrowRight size={16} />
      </Link>
    </Empty>
  );
}
