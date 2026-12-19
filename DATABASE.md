Users table (core profile & active thresholds)
CREATE TABLE IF NOT EXISTS users (
  id SERIAL PRIMARY KEY,
  email TEXT NOT NULL UNIQUE,
  display_name TEXT NOT NULL,
  current_ftp INTEGER NOT NULL DEFAULT 250,
  weight_kg NUMERIC(5,2) NOT NULL DEFAULT 75.0,
  max_hr INTEGER NOT NULL DEFAULT 190,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Historical thresholds (tracks FTP/weight changes over time)
CREATE TABLE IF NOT EXISTS threshold_history (
  id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  effective_date DATE NOT NULL,
  ftp_watts INTEGER NOT NULL,
  weight_kg NUMERIC(5,2),
  max_hr INTEGER,
  UNIQUE(user_id, effective_date)
);

-- 3. Workouts summary table (matches veloflux.routes/home-handler)
CREATE TABLE IF NOT EXISTS workouts (
  id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  workout_date DATE NOT NULL,
  title TEXT NOT NULL,
  sport_type TEXT NOT NULL DEFAULT 'road',
  duration_seconds INTEGER NOT NULL,
  distance_meters INTEGER DEFAULT 0,
  avg_power INTEGER,
  normalized_power INTEGER,
  tss NUMERIC(6,1),
  avg_hr INTEGER,
  notes TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_workouts_user_date ON workouts(user_id, workout_date DESC);

-- 4. Seed initial rider profile & sample rides
INSERT INTO users (email, display_name, current_ftp, weight_kg, max_hr)
VALUES ('rider@veloflux.local', 'Rider One', 285, 72.5, 188)
ON CONFLICT (email) DO NOTHING;

INSERT INTO threshold_history (user_id, effective_date, ftp_watts, weight_kg, max_hr)
VALUES (1, CURRENT_DATE - INTERVAL '30 days', 285, 72.5, 188)
ON CONFLICT (user_id, effective_date) DO NOTHING;

INSERT INTO workouts (user_id, workout_date, title, sport_type, duration_seconds, distance_meters, avg_power, normalized_power, tss, avg_hr, notes)
VALUES
  (1, CURRENT_DATE - INTERVAL '4 days', 'Z2 Endurance Base', 'road', 5400, 46500, 205, 212, 83.0, 142, 'Steady aerobic spin, low cardiac drift.'),
  (1, CURRENT_DATE - INTERVAL '2 days', '4x8m Threshold Intervals', 'indoor', 4200, 34000, 242, 268, 98.5, 166, 'Held 285-290W across all four blocks.'),
  (1, CURRENT_DATE, 'Morning Tempo Cruise', 'road', 3600, 31200, 235, 244, 73.2, 154, 'Crisp morning pace, legs felt snappy.');
