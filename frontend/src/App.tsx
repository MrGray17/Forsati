import { ArrowUpRight, LogOut, Menu, Moon, Sun, X } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import {
  Link,
  NavLink,
  Route,
  Routes,
  useLocation,
  useNavigate,
} from "react-router-dom";
import { api, getSession } from "./api";
import { ExperienceProvider } from "./components/Experience";
import { Empty, SignIn } from "./components/ui";
import { t } from "./i18n";
import { Admin } from "./screens/Admin";
import { Auth } from "./screens/Auth";
import { Candidate } from "./screens/Candidate";
import { Landing } from "./screens/Landing";
import { Market } from "./screens/Market";
import { Explorer, JobDetail } from "./screens/Public";

export function App() {
  const [session, setSession] = useState(getSession);
  const [menu, setMenu] = useState(false);
  const menuButton = useRef<HTMLButtonElement>(null);
  const [dark, setDark] = useState(
    localStorage.getItem("forsati-theme") === "dark",
  );
  useEffect(() => {
    document.documentElement.dataset.theme = dark ? "dark" : "light";
    localStorage.setItem("forsati-theme", dark ? "dark" : "light");
  }, [dark]);
  const navigate = useNavigate();
  const location = useLocation();
  useEffect(() => {
    setMenu(false);
    window.scrollTo({ top: 0, behavior: "instant" });
  }, [location.pathname]);
  useEffect(() => {
    if (!menu) return;
    const close = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        setMenu(false);
        menuButton.current?.focus();
      }
    };
    document.addEventListener("keydown", close);
    return () => document.removeEventListener("keydown", close);
  }, [menu]);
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
    <ExperienceProvider session={session}>
      <a className="skip" href="#content">
        Aller au contenu
      </a>
      <header className="header">
        <Link className="brand" to="/" aria-label="Forsati accueil">
          forsati<span className="brand-dot">.</span>
        </Link>
        <button
          className="icon mobile-menu"
          ref={menuButton}
          aria-label={menu ? "Fermer le menu" : "Ouvrir le menu"}
          aria-expanded={menu}
          aria-controls="main-navigation"
          onClick={() => setMenu(!menu)}
        >
          {menu ? <X /> : <Menu />}
        </button>
        <nav
          id="main-navigation"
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
        <div className="page-transition" key={location.pathname}>
          <Routes>
            <Route path="/" element={<Landing />} />
            <Route path="/offres" element={<Explorer />} />
            <Route path="/offres/:id" element={<JobDetail />} />
            <Route
              path="/connexion"
              element={
                <Auth
                  onSession={(s) => {
                    sessionStorage.setItem(
                      "forsati-session",
                      JSON.stringify(s),
                    );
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
        </div>
      </main>
      <footer className="footer wrap">
        <div className="footer-top">
          <div className="footer-brand">
            <Link className="brand" to="/" aria-label="Forsati accueil">
              forsati<span className="brand-dot">.</span>
            </Link>
            <p>
              Un regard éclairé sur les opportunités.
              <br />
              Une direction qui vous ressemble.
            </p>
          </div>
          <nav className="footer-links" aria-label="Explorer Forsati">
            <strong>Ouvrir le champ</strong>
            <Link to="/offres">Les opportunités</Link>
            <Link to="/marche">L’observatoire</Link>
            <Link to="/offres?type=PFE">Stages & premiers pas</Link>
          </nav>
          <nav className="footer-links" aria-label="Votre parcours">
            <strong>Partir de vous</strong>
            <Link to="/espace/profil" aria-label="Accéder à mon profil">
              Mon profil
            </Link>
            <Link to="/espace/cv">Mon CV & mes compétences</Link>
            <Link to="/espace/favoris">Mes favoris</Link>
          </nav>
        </div>
        <div className="footer-bottom">
          <span>Fait pour les talents au Maroc.</span>
          <span>Projet académique · ENSA Kénitra · 2026–2027</span>
          <span>Forsati — Chaque parcours ouvre un possible.</span>
        </div>
      </footer>
    </ExperienceProvider>
  );
}
