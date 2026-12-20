# VeloFlux

High-speed, zero-clutter cycling telemetry and training analytics web application built with Clojure, PostgreSQL, HTMX, and ClojureScript (`shadow-cljs` + Google Closure).

## Project Directory Layout

```text
veloflux/
├── data/                       # Local data & file storage (gitignored)
│   └── fit-archive/            # Raw uploaded .FIT activity files
├── resources/
│   ├── migrations/             # SQL schema migration files (if using Migratus/Ragtime)
│   └── public/                 # Static assets served at /public/*
│       ├── css/
│       │   └── style.css       # Main application & form validation styles
│       ├── img/                # Logos, icons, and static images
│       └── js/
│           ├── htmx.min.js     # Vendored HTMX library
│           └── main.js         # Compiled ClojureScript output (shadow-cljs)
└── src/
    └── veloflux/
        ├── assets/             # Static/bundled asset helpers
        ├── auth/               # Authentication & user profile feature
        │   ├── handlers.clj    # Auth HTTP handlers & session logic
        │   ├── specs.clj       # Auth form specs & validation messages
        │   └── views/
        │       └── landing.clj # Sign-in & profile creation HTMX views
        ├── dev/                # Development-only utilities (live reload)
        ├── fit/                # .FIT file parsing & archiving pipeline
        ├── http/               # HTTP response & HTMX header helpers
        ├── ui/                 # Shared Hiccup UI components
        │   ├── form.clj        # Reusable HTMX form & field components
        │   └── layout.clj      # Base HTML shell & navigation
        ├── workouts/           # Workout tracking & telemetry feature
        │   ├── db.clj          # Workout database queries
        │   ├── handlers.clj    # Workout HTTP & HTMX endpoints
        │   ├── specs.clj       # Workout form specs & validation rules
        │   └── views.clj       # Dashboard & detail drawer Hiccup views
        ├── client.cljs         # ClojureScript frontend entry point
        ├── core.clj            # Application entry point & Jetty server
        ├── db.clj              # Database connection pool & query helpers
        ├── routes.clj          # Top-level Reitit router configuration
        ├── store.clj           # In-memory state / session store
        └── validation.clj      # Shared clojure.spec & inline validation helpers
```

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
   
## Form & Validation Pattern

1. **Specs (`<feature>/specs.clj`)**: Define reusable field specs and per-form `s/keys` specs alongside an `error-messages` lookup map.
2. **Validation (`veloflux.validation`)**: Handlers call `(validate-form ::my-spec params)` (or `validate-fields` for inline predicates) to produce `{:field-key "Error message"}`.
3. **UI (`veloflux.ui.form`)**: Views render `(htmx-form {:values params :errors errors ...})`, swapping `#<form-id>-wrapper` via `outerHTML` to preserve typed values and display inline `.field-error` messages.

