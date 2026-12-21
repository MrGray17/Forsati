import { ArrowRight, Check, UserRound } from "lucide-react";
import { useState, type FormEvent } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { api, type Session } from "../api";
import { Feedback } from "../components/ui";

export function Auth({ onSession }: { onSession: (s: Session) => void }) {
  const [register, setRegister] = useState(false);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const navigate = useNavigate();
  const location = useLocation();
  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      const s = await api<Session>(
        "/auth/" + (register ? "register" : "login"),
        { method: "POST", body: JSON.stringify({ email, password }) },
      );
      onSession(s);
      const from = (location.state as { from?: string } | null)?.from;
      navigate(
        from?.startsWith("/") && !from.startsWith("//") ? from : "/espace",
      );
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  };
  return (
    <section className="auth-layout wrap section">
      <div>
        <div className="eyebrow">CHAQUE PARCOURS COMMENCE QUELQUE PART</div>
        <h1 className="page-title">
          La suite s’écrit
          <br />
          <em>avec vous.</em>
        </h1>
        <p className="intro">
          Vos compétences, vos préférences et les opportunités qui font le lien.
        </p>
        <div className="auth-benefits">
          <p>
            <Check size={18} /> Des recommandations expliquées
          </p>
          <p>
            <Check size={18} /> Un profil que vous gardez sous contrôle
          </p>
          <p>
            <Check size={18} /> Vos opportunités au même endroit
          </p>
        </div>
      </div>
      <form className="auth-form panel" onSubmit={(e) => void submit(e)}>
        <UserRound size={25} />
        <h2>{register ? "Créer mon compte" : "Heureux de vous retrouver."}</h2>
        <label>
          Adresse e-mail
          <input
            type="email"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            maxLength={254}
          />
        </label>
        <label>
          Mot de passe
          <input
            aria-label="Mot de passe"
            aria-describedby="password-help"
            type="password"
            autoComplete={register ? "new-password" : "current-password"}
            minLength={12}
            maxLength={72}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <small id="password-help">
            12 à 72 caractères. Choisissez une phrase secrète unique.
          </small>
        </label>
        <Feedback error={error} />
        <button className="button" disabled={busy}>
          {busy
            ? "Veuillez patienter…"
            : register
              ? "Créer mon compte"
              : "Se connecter"}
          <ArrowRight size={17} />
        </button>
        <button
          type="button"
          className="text-link"
          onClick={() => {
            setRegister(!register);
            setError("");
          }}
        >
          {register
            ? "J’ai déjà un compte"
            : "Première visite ? Créer un compte"}
        </button>
        <small>
          Vos données servent à votre profil. Vous pouvez supprimer votre compte
          depuis les paramètres du profil.
        </small>
      </form>
    </section>
  );
}
