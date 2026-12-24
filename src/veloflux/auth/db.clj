(ns veloflux.auth.db
  (:require [honey.sql :as sql]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [veloflux.db :refer [query! query-one!]])
  (:import [java.time LocalDate]))

(def ^:private user-columns
  [:id [:display-name :name] :email :birthday :current-ftp :weight-kg :max-hr])

(defn create-user [ds {:keys [name email birthday]}]
  (jdbc/execute-one!
   ds
   (sql/format {:insert-into :users
                :values      [{:display-name name
                               :email        email
                               :birthday     (LocalDate/parse birthday)}]
                :returning   user-columns})))

(defn find-user-by-email [ds {:keys [email]}]
  (jdbc/execute-one!
   ds
   (sql/format {:select user-columns
                :from   [:users]
                :where  [:= :email email]})
   {:builder-fn rs/as-unqualified-lower-maps}))
