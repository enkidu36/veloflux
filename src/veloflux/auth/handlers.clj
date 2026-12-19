(ns veloflux.auth.handlers
  (:require [clojure.string :as str]
            [honey.sql :as sql]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [veloflux.http.response :as http]
            [veloflux.auth.views.landing :as auth]
            [veloflux.ui.layout :as ui]
            [veloflux.workouts.db :as wdb]
            [veloflux.workouts.views :as workout-views])
  (:import [java.time LocalDate]))

(defonce current-user (atom nil))

(defn- htmx-request? [req]
  (= "true" (get-in req [:headers "hx-request"])))

(defn- render-auth [req title panel]
  (if (htmx-request? req)
    (http/fragment-response panel)
    (http/html-response (ui/page title (auth/landing panel)))))

(defn home [ds]
  (fn [_req]
    (if @current-user
      (let [workouts (wdb/list-recent ds 20)]
        (http/html-response
         (ui/page "Dashboard" (workout-views/dashboard-section workouts))))
      (http/html-response
       (ui/page "Sign In" (auth/landing (auth/sign-in)))))))

(defn show-login [_ds]
  (fn [req]
    (render-auth req "Sign In" (auth/sign-in))))

(defn show-create-profile [_ds]
  (fn [req]
    (render-auth req "Create Profile" (auth/create-profile))))

(defn handle-login [ds]
  (fn [req]
    (let [email (some-> (get-in req [:form-params "email"]) str/trim str/lower-case)
          user  (jdbc/execute-one!
                 ds
                 (sql/format {:select [:id :name :email]
                              :from   [:user-profile]
                              :where  [:= :email email]})
                 {:builder-fn rs/as-unqualified-lower-maps})]
      (if user
        (do
          (reset! current-user user)
          (http/hx-redirect "/"))
        (http/fragment-response
         [:p.error "No profile found for that email. Click \"Create a profile\" below."])))))

(defn handle-save-profile [ds]
  (fn [req]
    (let [name-str (some-> (get-in req [:form-params "name"]) str/trim)
          email    (some-> (get-in req [:form-params "email"]) str/trim str/lower-case)
          bday-str (get-in req [:form-params "birthday"])]
      (if (or (str/blank? name-str) (str/blank? email) (str/blank? bday-str))
        (http/fragment-response [:p.error "Please fill in all fields."])
        (try
          (let [user (jdbc/execute-one!
                      ds
                      (sql/format {:insert-into :user-profile
                                   :values      [{:name     name-str
                                                  :email    email
                                                  :birthday (LocalDate/parse bday-str)}]
                                   :returning   [:id :name :email]})
                      {:builder-fn rs/as-unqualified-lower-maps})]
            (reset! current-user user)
            (http/hx-redirect "/"))
          (catch org.postgresql.util.PSQLException e
            (if (= "23505" (.getSQLState e))
              (http/fragment-response [:p.error "An account with that email already exists."])
              (throw e))))))))

(defn handle-logout []
  (fn [_req]
    (reset! current-user nil)
    (http/hx-redirect "/")))

(defn routes [ds]
  [["/"             {:get  {:handler (home ds)}}]
   ["/login"        {:get  {:handler (show-login ds)}
                     :post {:handler (handle-login ds)}}]
   ["/profile/new"  {:get  {:handler (show-create-profile ds)}}]
   ["/profile/save" {:post {:handler (handle-save-profile ds)}}]
   ["/logout"       {:post {:handler (handle-logout)}}]])
