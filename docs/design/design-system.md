# Forsati — design system Chocolate Truffle

12 December 2026. This is the implemented React interface, replacing emerald branding. [Visual gallery](gallery.html) · [Design audit](audit.md).

## Identity and composition

Instrument Serif supplies the editorial voice: wordmark, large headings and selective italic emphasis. Manrope supplies controls, body copy, tables and data labels. The landing moves from a career chapter to opportunities, an explanation of the product, personal preferences, observed sample and a final action. The typographic poster is original composition; no stock partners, testimonials, invented outcomes or decorative dashboard metrics are used.

| Primitive | Exact value | Use |
| --- | --- | --- |
| Chocolate | #713600 | Brand emphasis and light-theme links |
| Caramel | #C05800 | Small accent, focus and wordmark punctuation |
| Cream | #FDFBD4 | Editorial surfaces and inverse text |
| Espresso | #38240D | Main text, primary action, inverse sections |

Use semantic variables from `frontend/src/tokens.css`: `--canvas`, `--surface`, `--ink`, `--muted`, `--brand`, `--action`, `--action-text`, `--control-border`, `--focus`, `--danger`, `--positive`. Do not assign the accent indiscriminately to small text: its contrast depends on the background. Dark mode changes semantic roles without changing the four identity primitives. [34 measured contrast pairs](contrast.json) cover the intended text/control combinations.

## Typography and assets

`--font-editorial` = Instrument Serif; `--font-ui` = Manrope Variable with system fallback. Fluid display/page/section scales use `clamp()`. Headlines use normal 400, with italic 400 as an editorial accent; UI uses the variable 200–800 font. Three locally served Latin WOFF2 assets total **67,692 bytes**, preloaded with `font-display: swap`. No remote font/style request is needed. Package versions: Instrument Serif 5.3.1, Manrope 5.3.2. Preserve the full SIL Open Font License notices in `frontend/public/licenses`; font files are unmodified distributions. Lucide provides interface icons, not corporate logos.

## Layout and motion

Spacing steps are 4, 8, 12, 16, 24, 32, 48, 64, 96 and 128 px (`--space-1` through `--space-10`). Layout declarations use these tokens; optical exceptions remain explicit. Gutters change at 1100 and 640 px. Layout adaptations at 1100/850/640 px support the four acceptance widths; workspace navigation becomes horizontally scrollable on narrow screens, while data tables scroll inside their own containers. Main content remains within the viewport. The 1280 px content container and editorial whitespace establish hierarchy.

Corners use 2/4 px tokens. Elevation is restrained: one semantic shadow and a modal scrim. Transitions use 140/220 ms tokens and the central easing curve. Route entry and button feedback are short; reduced-motion removes animation and transitions. There are no continuous decorative animations. Browser-measured font, keyboard and motion evidence is in [font-motion-keyboard.json](font-motion-keyboard.json).

## Components and usage

| Component | Contract |
| --- | --- |
| `JobCard` | Source facts, optional predicted domain/skills, honest unknown values, actual save state, optional compare selection. |
| `Dialog` | Native modal dialog, accessible title, focus containment, Escape/backdrop/close control and browser focus restoration. Comparison is limited to three jobs. |
| `ExperienceProvider` | Shared saved/pending state, authenticated PUT/DELETE, login return path and success/error announcements. No optimistic success before API response. |
| `DataState` / `Loading` / `Empty` | Reusable skeleton, retryable error and purposeful zero-data state. No simulated delay in the product. |
| `Feedback` | Accessible error/status messages for forms. Keep submitted values and meaningful validation labels. |
| `Bars` | Real counts and visible text values, sample disclaimer, responsive horizontal charts. Never imply national representativeness. |

Use `.button`, `.button.secondary`, `.button.danger`, `.icon`, `.text-link`, `.panel`, `.table-wrap`, `.tags` and labelled native form controls. Brand wordmark styles are scoped to `a.brand`; category badges use `.tag.brand` without inheriting logo typography. Decorative icons/monogram do not replace accessible labels. Icon controls expose French labels, pressed/expanded state where applicable and visible keyboard focus. Authentication, profile confirmation and account deletion continue to use the existing API.

Styles enter through `src/app.css`, in the deliberate order **fonts → tokens → structural styles → editorial refinements**. Keep that single side-effect import in `main.tsx`. The structural sheet preserves existing screen layouts; editorial refinements control the new visual identity. Avoid adding independent screen palettes or another competing global theme.

## Reproduce the evidence

From the repository root, with Node 24, installed frontend dependencies and Chromium:

```powershell
npm --prefix frontend ci
npm --prefix frontend exec playwright install chromium
docker compose up --build -d
$env:E2E_BASE_URL='http://127.0.0.1:3000'
$env:E2E_REAL_BACKEND='1' # disposable, empty local/CI application only
npm --prefix frontend run e2e
node scripts/check-contrast.mjs
$env:DESIGN_BASE_URL='http://127.0.0.1:3000'
node scripts/visual-audit.mts
```

The real candidate test creates a synthetic account/PDF and deletes the account. Browser visual fixtures only intercept requests; they are never imported into application code or inserted into PostgreSQL. Every simulated capture carries a visible test watermark, and fixture organizations/descriptions explicitly identify themselves as fictitious. `DESIGN_WIDTHS` and `DESIGN_CASES` permit targeted recapture while preserving other recorded cases. Results include target origin so Vite and compiled-container captures remain distinguishable.

The 88-view initial gallery predates real collection. Its zero-data cases assumed a fresh empty instance. Use a separate empty test deployment to reproduce those particular states; never delete retained business data for screenshots. Current genuine-data flows and captures are recorded by `scripts/verify-live-data.mjs`.
