# VeloFlux

High-speed, zero-clutter cycling telemetry and training analytics web application built with Clojure, PostgreSQL, HTMX, and ClojureScript (`shadow-cljs` + Google Closure).

## Prerequisites

- **Java (JDK 17+)** & **Clojure CLI (`clojure`)**
- **PostgreSQL** running locally (with the `veloflux` database initialized)
- **Node.js** (required by `shadow-cljs` to run the ClojureScript compiler)

## Daily Development Startup

1. **Navigate to the project root:**
   ```bash
   cd ~/path/to/veloflux
   ```

2. **Terminal 1 — Start the ClojureScript & CSS live-reload watcher:**
   ```bash
   clojure -M:cljs watch app
   ```
   Wait until you see `[:app] Build completed`. Changes to `.cljs` files and `resources/public/css/style.css` hot-reload automatically in the browser.

3. **Terminal 2 — Start the Clojure backend server (with auto-reload):**
   ```bash
   clojure -M:dev
   ```
   Starts Jetty at `http://localhost:3000`. Saving `.clj` files in `src/` automatically reloads modified namespaces on the next request.

4. **Open the app:**
   Visit `http://localhost:3000` in your browser.

## Environment Variables (Optional)

By default, `veloflux.db` connects to PostgreSQL using local defaults. Override any of these in your shell if needed:

| Variable | Default | Description |
| :--- | :--- | :--- |
| `PORT` | `3000` | HTTP server port |
| `PGHOST` | `localhost` | PostgreSQL host |
| `PGPORT` | `5432` | PostgreSQL port |
| `PGDATABASE` | `veloflux` | Database name |
| `PGUSER` | `postgres` | Database user |
| `PGPASSWORD` | `""` | Database password |

## Database Quick Reference (`psql`)

Connect to the database from your terminal:
```bash
psql -d veloflux
```

Useful `psql` commands inside the prompt:
- `\dt` — List all tables (`users`, `threshold_history`, `workouts`)
- `\l` — List all databases on the server
- `\q` — Exit `psql`

## Production Build

1. **Compile optimized ClojureScript bundle:**
   ```bash
   clojure -M:cljs release app
   ```
2. **Run backend without dev reloader:**
   ```bash
   clojure -M:run
   ```
