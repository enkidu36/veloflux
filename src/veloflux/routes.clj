(ns veloflux.routes
  (:require [hiccup2.core :as h]
            [reitit.ring :as ring]
            [ring.middleware.params :as params]
            [veloflux.db :as db]))

(defn html-response [hiccup-body]
  {:status  200
   :headers {"Content-Type" "text/html; charset=utf-8"}
   :body    (str "<!DOCTYPE html>" (h/html hiccup-body))})

(defn fragment-response [hiccup-body]
  {:status  200
   :headers {"Content-Type" "text/html; charset=utf-8"}
   :body    (str (h/html hiccup-body))})

(defn layout [title & content]
  [:html {:lang "en"}
   [:head
    [:meta {:charset "utf-8"}]
    [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
    [:title (str title " — VeloFlux")]
    [:link {:rel "preconnect" :href "https://googleapis.com"}]
    [:link {:rel "preconnect" :href "https://gstatic.com" :crossorigin "anonymous"}]
    [:link {:rel "stylesheet"
            :href "https://googleapis.com"}]
    [:link {:rel "stylesheet" :href "/css/style.css"}]
    [:script {:src "/js/htmx.min.js"}]
    [:script {:src "/js/main.js" :defer true}]]
   [:body
    [:header.topbar
     [:strong "VELOFLUX"]]
    [:main.container content]]])

(defn title-display-fragment [{:keys [id title]}]
  [:h2#workout-title
   {:hx-get     (str "/workouts/" id "/edit")
    :hx-trigger "click"
    :hx-swap    "outerHTML"
    :title      "Click to edit title"
    :style      "cursor: pointer; display: inline-block;"}
   title])

(defn workout-detail-fragment [{:keys [id title workout-date sport-type duration-seconds
                                       distance-meters avg-power normalized-power tss avg-hr notes]}]
  (let [mins    (quot (or duration-seconds 0) 60)
        dist-km (format "%.1f" (/ (double (or distance-meters 0)) 1000.0))
        if-val  (if normalized-power (format "%.2f" (/ (double normalized-power) 285.0)) "—")]
    [:div
     [:div {:style "display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;"}
      [:div
       (title-display-fragment {:id id :title title})
       [:div {:style "margin-top: 4px;"}
        [:span.badge-accent (str sport-type " · " workout-date)]]]
      [:button.btn-primary {:type "button" :data-close-drawer "workout-detail"} "Close ✕"]]

     ;; Top Telemetry Strip (Tabular Numerals)
     [:div.numeric
      {:style "display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; padding: 12px; background: var(--bg-elevated); border-radius: var(--radius-sm); margin-bottom: 16px;"}
      [:div [:div {:style "font-size: 11px; color: var(--text-muted);"} "DURATION"] [:strong mins " min"]]
      [:div [:div {:style "font-size: 11px; color: var(--text-muted);"} "DISTANCE"] [:strong dist-km " km"]]
      [:div [:div {:style "font-size: 11px; color: var(--text-muted);"} "AVG POWER"] [:strong (or avg-power "—") " W"]]
      [:div [:div {:style "font-size: 11px; color: var(--text-muted);"} "NORM POWER"] [:strong (or normalized-power "—") " W"]]
      [:div [:div {:style "font-size: 11px; color: var(--text-muted);"} "IF / TSS"] [:strong if-val " · " (or tss "—")]]
      [:div [:div {:style "font-size: 11px; color: var(--text-muted);"} "AVG HR"] [:strong (or avg-hr "—") " bpm"]]]

     ;; Server-Rendered SVG Zone Distribution Bar
     [:div {:style "margin-bottom: 12px;"}
      [:div {:style "font-size: 11px; font-weight: 600; color: var(--text-muted); margin-bottom: 6px;"}
       "ESTIMATED INTENSITY DISTRIBUTION"]
      [:svg {:viewBox "0 0 600 18" :width "100%" :height "18" :style "border-radius: 4px; overflow: hidden;"}
       [:rect {:x "0"   :y "0" :width "120" :height "18" :fill "var(--zone-1)"}]
       [:rect {:x "120" :y "0" :width "210" :height "18" :fill "var(--zone-2)"}]
       [:rect {:x "330" :y "0" :width "130" :height "18" :fill "var(--zone-3)"}]
       [:rect {:x "460" :y "0" :width "95"  :height "18" :fill "var(--zone-4)"}]
       [:rect {:x "555" :y "0" :width "45"  :height "18" :fill "var(--zone-5)"}]]]

     (when (seq notes)
       [:p {:style "margin: 0; color: var(--text-muted); font-size: 13px;"} notes])]))


(defn home-handler [ds]
  (fn [_req]
    (let [workouts (db/query! ds {:select   [:id :title :workout-date :duration-seconds :avg-power :tss]
                                  :from     [:workouts]
                                  :order-by [[:workout-date :desc]]
                                  :limit    20})]
      (html-response
       (layout "Dashboard"
         [:section
          [:h1 "Recent Workouts"]
          (if (seq workouts)
            [:table.telemetry-table
             [:thead
              [:tr [:th "Date"] [:th "Title"] [:th "Duration"] [:th "Avg Power"] [:th "TSS"]]]
             [:tbody
              (for [{:keys [id title workout-date duration-seconds avg-power tss]} workouts]
                [:tr {:id        (str "workout-row-" id)
                      :hx-get    (str "/workouts/" id)
                      :hx-target "#workout-detail"}
                 [:td (str workout-date)]
                 [:td title]
                 [:td (quot (or duration-seconds 0) 60) "m"]
                 [:td (or avg-power "—") " W"]
                 [:td (or tss "—")]])]]
            [:p "No workouts logged yet."])
          [:div#workout-detail]])))))

(defn workout-detail-handler [ds]
  (fn [req]
    (let [id      (parse-long (get-in req [:path-params :id]))
          workout (db/query-one! ds {:select [:*] :from [:workouts] :where [:= :id id]})]
      (if workout
        (fragment-response (workout-detail-fragment workout))
        {:status 404 :body "Workout not found"}))))

(defn edit-title-handler [ds]
  (fn [req]
    (let [id      (parse-long (get-in req [:path-params :id]))
          workout (db/query-one! ds {:select [:id :title] :from [:workouts] :where [:= :id id]})]
      (fragment-response
       [:form {:hx-post   (str "/workouts/" id)
               :hx-target "#workout-title-form"
               :hx-swap   "outerHTML"
               :id        "workout-title-form"
               :style     "display: inline-flex; gap: 8px;"}
        [:input {:type "text" :name "title" :value (:title workout) :autofocus true}]
        [:button.btn-primary {:type "submit"} "Save"]]))))

(defn update-title-handler [ds]
  (fn [req]
    (let [id        (parse-long (get-in req [:path-params :id]))
          new-title (get-in req [:form-params "title"])]
      (db/query-one! ds {:update :workouts
                         :set    {:title new-title}
                         :where  [:= :id id]})
      ;; Return updated title + out-of-band swap to update the table row cell too
      (fragment-response
       [:<>
        (title-display-fragment {:id id :title new-title})
        [:td {:hx-swap-oob (str "innerHTML:#workout-row-" id " td:nth-child(2)")}
         new-title]]))))

(defn app [ds]
  (ring/ring-handler
   (ring/router
    [["/"                  {:get  {:handler (home-handler ds)}}]
     ["/workouts/:id"      {:get  {:handler (workout-detail-handler ds)}
                            :post {:handler (update-title-handler ds)}}]
     ["/workouts/:id/edit" {:get  {:handler (edit-title-handler ds)}}]]
    {:data {:middleware [params/wrap-params]}})
   (ring/routes
    (ring/create-resource-handler {:path "/"})
    (ring/create-default-handler))))
