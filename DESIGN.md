# VeloFlux — Architecture & Design Decisions

## 1. Core Philosophy
- **Radical Speed & Zero-Clutter UX:** No full-page reloads, no modal popups, and no loading spinners on fast (<50ms) interactions.
- **Server-First Simplicity:** Clojure renders HTML; PostgreSQL stores and indexes all telemetry; client-side code stays thin and surgical.
- **Data Ownership:** Local-first PostgreSQL schema with point-in-time historical thresholds so past rides always calculate against the FTP/weight active on the ride date.

## 2. Tech Stack & Responsibilities
- **Backend (`src/veloflux/*.clj`):** Clojure 1.12, Ring + Jetty (`ring-devel` in `:dev`), Reitit, Hiccup 2.
- **Database (`veloflux` on PostgreSQL):** `next.jdbc`, HoneySQL, HikariCP connection pooling.
  - Core tables: `users`, `threshold_history`, `workouts`, and (planned) `workout_records` for second-by-second telemetry.
- **Interactivity:** Local HTMX (`/js/htmx.min.js`) for sub-50ms partial DOM swaps, inline editing, and out-of-band (`hx-swap-oob`) table updates.
- **Frontend (`src/veloflux/client.cljs`):** ClojureScript via `shadow-cljs` using **Google Closure (`goog.*`)** (`goog.events`, `goog.dom`, `goog.dom.classlist`)—no React, no Alpine.js.

## 3. Visual & Typography System ("Marina" Theme)
- **Fonts:** `Inter` for UI labels, titles, and controls; `IBM Plex Sans` with `font-variant-numeric: tabular-nums` for all watts, heart rate, duration, and TSS numbers so columns align without jitter.
- **Color Palette (`resources/public/css/style.css`):**
  - `#FFF1E7` (`--marina-cream`): Page canvas background
  - `#FFFFFF` (`--bg-surface`): Data cards and slideout drawer surfaces
  - `#B5D2E6` (`--marina-sky`): Interactive hover washes, borders, and badges
  - `#326080` (`--marina-navy`): Top bar, section headers, primary buttons, and active drawer borders
  - `#805232` (`--marina-earth`): Warm tactile accents and active row-hover indicators

## 4. Planned Differentiators & Roadmap
- **MVP Vertical Slice (Current):** Workout dashboard, slideout detail drawer (`#workout-detail`), inline title editing, and server-rendered `<svg>` zone bars.
- **Next Up:** Manual workout logging drawer with automatic IF/TSS calculation from `threshold_history`, followed by `.fit` file ingestion.
- **Advanced Analytics & GPU Island:**
  - Dynamic Critical Power (CP) / W' modeling, indoor vs. outdoor threshold separation, and kilojoule-decay (durability) tracking.
  - High-speed **WebGL2 (`Float32Array`)** `<canvas>` island mounted via `htmx:load` for 120fps second-by-second scrubbing and shader-driven power zone coloring.
