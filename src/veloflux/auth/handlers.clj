(ns veloflux.auth.handlers
  (:require [clojure.string :as str]
            [honey.sql :as sql]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [veloflux.auth.specs :as auth-specs]
            [veloflux.auth.views.landing :as auth]
            [veloflux.http.response :as http]
            [veloflux.ui.layout :as ui]
            [veloflux.validation :as v]
            [veloflux.ui.home :as home-ui]
            [veloflux.workouts.db :as wdb]
            [veloflux.workouts.views :as workout-views])
  (:import [java.time LocalDate]
           [org.postgresql.util PSQLException]))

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

(def ^:private user-columns
  [:id [:display-name :name] :email :birthday :current-ftp :weight-kg :max-hr])

(defn handle-login [ds]
  (fn [req]
    (let [params (-> (:form-params req)
                     v/normalize-params
                     (update :email #(some-> % str/lower-case)))]
      (if-let [errors (v/validate-form ::auth-specs/sign-in-form
                                       params
                                       auth-specs/error-messages)]
        (http/fragment-response
         (auth/sign-in-form {:values params :errors errors}))
        (if-let [user (jdbc/execute-one!
                       ds
                       (sql/format {:select user-columns
                                    :from   [:users]
                                    :where  [:= :email (:email params)]})
                       {:builder-fn rs/as-unqualified-lower-maps})]
          (do
            (reset! current-user user)
            (http/hx-redirect "/"))
          (http/fragment-response
           (auth/sign-in-form
            {:values params
             :errors {:email "No profile found for that email. Click \"Create a profile\" below."}})))))))

(defn handle-save-profile [ds]
  (fn [req]
    (let [params (-> (:form-params req)
                     v/normalize-params
                     (update :email #(some-> % str/lower-case)))]
      (if-let [errors (v/validate-form ::auth-specs/create-profile-form
                                       params
                                       auth-specs/error-messages)]
        (http/fragment-response
         (auth/create-profile-form {:values params :errors errors}))
        (try
          (let [user (jdbc/execute-one!
                      ds
                      (sql/format {:insert-into :users
                                   :values      [{:display-name (:name params)
                                                  :email        (:email params)
                                                  :birthday     (LocalDate/parse (:birthday params))}]
                                   :returning   user-columns})
                      {:builder-fn rs/as-unqualified-lower-maps})]
            (reset! current-user user)
            (http/hx-redirect "/"))
          (catch PSQLException e
            (if (= "23505" (.getSQLState e))
              (http/fragment-response
               (auth/create-profile-form
                {:values params
                 :errors {:email "An account with that email already exists."}}))
              (throw e))))))))


(defn handle-logout []
  (fn [_req]
    (reset! current-user nil)
    (http/hx-redirect "/")))

(defn home [ds]
  (fn [_req]
    (if-let [user @current-user]
      (let [workouts (wdb/list-recent ds 5)]
        (http/html-response
         (ui/page "Home" (home-ui/home-section user workouts))))
      (http/html-response
       (ui/page "Sign In" (auth/landing (auth/sign-in)))))))


(defn routes [ds]
  [["/"             {:get  {:handler (home ds)}}]
   ["/login"        {:get  {:handler (show-login ds)}
                     :post {:handler (handle-login ds)}}]
   ["/profile/new"  {:get  {:handler (show-create-profile ds)}}]
   ["/profile/save" {:post {:handler (handle-save-profile ds)}}]
   ["/logout"       {:post {:handler (handle-logout)}}]])
