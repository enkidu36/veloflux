(ns veloflux.db
  (:require [honey.sql :as sql]
            [next.jdbc :as jdbc]
            [next.jdbc.date-time]
            [next.jdbc.connection :as connection]
            [next.jdbc.result-set :as rs])
  (:import [com.zaxxer.hikari HikariDataSource]))

(defn start-pool!
  "Starts a HikariCP connection pool using DATABASE_URL or local defaults."
  ([]
   (start-pool!
    {:dbtype   "postgresql"
     :dbname   (or (System/getenv "PGDATABASE") "veloflux")
     :host     (or (System/getenv "PGHOST") "localhost")
     :port     (parse-long (or (System/getenv "PGPORT") "5432"))
     :user     (or (System/getenv "PGUSER") "postgres")
     :password (or (System/getenv "PGPASSWORD") "")}))
  ([db-spec]
   (connection/->pool HikariDataSource db-spec)))

(defn stop-pool! [^HikariDataSource ds]
  (when ds (.close ds)))

(defn query! [ds sql-map]
  (jdbc/execute! ds (sql/format sql-map)
                 {:builder-fn rs/as-unqualified-kebab-maps}))

(defn query-one! [ds sql-map]
  (jdbc/execute-one! ds (sql/format sql-map)
                     {:builder-fn rs/as-unqualified-kebab-maps}))
