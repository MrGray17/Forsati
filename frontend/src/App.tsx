import { ArrowUpRight, LogOut, Menu, Moon, Sun, X } from "lucide-react";
import { useEffect, useState } from "react";
import { Link, NavLink, Route, Routes, useNavigate } from "react-router-dom";
import { api, getSession } from "./api";
import { Empty, SignIn } from "./components/ui";
import { t } from "./i18n";
import { Admin } from "./screens/Admin";
import { Auth } from "./screens/Auth";
import { Candidate } from "./screens/Candidate";
import { Market } from "./screens/Market";
import { Explorer, JobDetail, Landing } from "./screens/Public";

export function App() {
  const [session, setSession] = useState(getSession);
  const [menu, setMenu] = useState(false);
  const [dark, setDark] = useState(
    localStorage.getItem("forsati-theme") === "dark",
  );
  useEffect(() => {
    document.documentElement.dataset.theme = dark ? "dark" : "light";
    localStorage.setItem("forsati-theme", dark ? "dark" : "light");
  }, [dark]);
  const navigate = useNavigate();
  const logout = async () => {
    try {
      await api("/me/logout", { method: "POST" });
    } finally {
      sessionStorage.removeItem("forsati-session");
      setSession(null);
      navigate("/");
    }
  };
  return (
    <>
      <a className="skip" href="#content">
        Aller au contenu
      </a>
      <header className="header">
        <Link className="brand" to="/" aria-label="Forsati accueil">
          <span className="brand-symbol">
            f<span>↗</span>
          </span>
          forsati<span className="brand-dot">.</span>
        </Link>
        <button
          className="icon mobile-menu"
          aria-label="Ouvrir le menu"
          onClick={() => setMenu(!menu)}
        >
          {menu ? <X /> : <Menu />}
        </button>
        <nav
          aria-label="Navigation principale"
          className={menu ? "nav open" : "nav"}
          onClick={() => setMenu(false)}
        >
          <NavLink to="/offres">{t.explore}</NavLink>
          <NavLink to="/marche">{t.market}</NavLink>
          {session && <NavLink to="/espace">Mon espace</NavLink>}
          {session?.role === "ADMIN" && (
            <NavLink to="/admin">Administration</NavLink>
          )}
        </nav>
        <div className="header-actions">
          <button
            className="icon"
            aria-label={
              dark ? "Activer le thème clair" : "Activer le thème sombre"
            }
            onClick={() => setDark(!dark)}
          >
            {dark ? <Sun size={19} /> : <Moon size={19} />}
          </button>
          {session ? (
            <button
              className="icon"
              onClick={() => void logout()}
              aria-label="Se déconnecter"
            >
              <LogOut size={19} />
            </button>
          ) : (
            <Link className="button small" to="/connexion">
              Se connecter <ArrowUpRight size={15} />
            </Link>
          )}
        </div>
      </header>
      <main id="content">
        <Routes>
          <Route path="/" element={<Landing />} />
          <Route path="/offres" element={<Explorer />} />
          <Route path="/offres/:id" element={<JobDetail />} />
          <Route
            path="/connexion"
            element={
              <Auth
                onSession={(s) => {
                  sessionStorage.setItem("forsati-session", JSON.stringify(s));
                  setSession(s);
                }}
              />
            }
          />
          <Route path="/marche" element={<Market />} />
          <Route
            path="/espace/*"
            element={session ? <Candidate /> : <SignIn />}
          />
          <Route
            path="/admin"
            element={session?.role === "ADMIN" ? <Admin /> : <SignIn />}
          />
          <Route
            path="*"
            element={
              <Empty title="Cette page n’existe pas">
                <Link to="/">Retour à l’accueil</Link>
              </Empty>
            }
          />
        </Routes>
      </main>
      <footer>
        <Link className="brand" to="/">
          forsati<span className="brand-dot">.</span>
        </Link>
        <span>Votre prochain chapitre commence ici.</span>
        <span>Projet académique · ENSA Kénitra · 2026–2027</span>
      </footer>
    </>
  );
}
