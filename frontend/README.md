# Frontend — Admin Dashboard

React 19 + Vite admin dashboard for the customer support ticketing system. Plain JavaScript (JSX) — no TypeScript, no `tsc` build step.

## Stack

- **React 19** + **Vite** (`@vitejs/plugin-react`)
- **Tailwind CSS v4** via the `@tailwindcss/vite` plugin — no `tailwind.config.js`/PostCSS setup; enabled by the Vite plugin plus a single `@import "tailwindcss";` in `src/index.css`
- **React Router** (`react-router-dom`) for routing
- **Axios** for API calls
- **Vitest** + **React Testing Library** for unit tests
- **Playwright** for e2e tests
- **oxlint** for linting (config in `.oxlintrc.json`, plugins: `react` and `oxc` only)

`vite.config.js` proxies `/api/*` to `http://localhost:8080`, so app code can call the backend with relative paths (e.g. `fetch('/api/health')`) during dev without CORS issues.

## Getting started

```bash
npm install
npm run dev
```

Dev server runs at `http://localhost:5173`. The Spring Boot backend (port 8080) and a local MySQL instance must already be running for API calls to work — see the root `CLAUDE.md` for details.

## Scripts

| Command | Description |
| --- | --- |
| `npm run dev` | Start the dev server (port 5173) |
| `npm run build` | Production build (`vite build`, no type-check step) |
| `npm run preview` | Preview a production build |
| `npm run lint` | Lint with oxlint |
| `npm run test` | Run Vitest unit tests once |
| `npm run test:watch` | Run Vitest in watch mode |
| `npm run test:e2e` | Run Playwright e2e tests |

## Project structure

```
src/
  api/         # axios instance + API call modules
  assets/      # static assets
  components/  # reusable UI components
  context/     # React context providers (e.g. auth)
  pages/       # route-level page components
  test/        # test setup (jest-dom matchers, cleanup)
```

## Testing

- **Unit tests** live next to the code as `*.test.js`/`*.test.jsx` (e.g. `api/auth.test.js`, `components/ProtectedRoute.test.jsx`). They use Vitest + Testing Library in a jsdom environment; `../api/axios` is mocked with `vi.mock` so they don't hit the network. Setup lives in `src/test/setup.js`.
- **E2E tests** live in `e2e/*.spec.js` (Playwright, config in `playwright.config.js`). The Playwright config only manages the frontend dev server — the backend and MySQL must already be running before running `npm run test:e2e`. Tests log in with the seeded admin credentials (defaults to `admin`/`admin123`); if you've overridden `ADMIN_USERNAME`/`ADMIN_PASSWORD` on the backend, pass matching `E2E_ADMIN_USERNAME`/`E2E_ADMIN_PASSWORD` env vars. Only Chromium is installed (`npx playwright install chromium`).

## Notes

- This project was originally bootstrapped from Vite's `react-ts` template and later fully converted to plain JavaScript. There is no `tsconfig*.json` and no `@types/*` packages — don't reintroduce TypeScript tooling.
