(ns veloflux.workouts.views)

(defn title-display [{:keys [id title]}]
  [:h2#workout-title
   {:hx-get     (str "/workouts/" id "/edit")
    :hx-trigger "click"
    :hx-swap    "outerHTML"
    :title      "Click to edit title"
    :style      "cursor: pointer; display: inline-block; margin: 0;"}
   title])

(defn title-edit-form [{:keys [id title]}]
  [:form {:hx-post   (str "/workouts/" id)
          :hx-target "#workout-title-form"
          :hx-swap   "outerHTML"
          :id        "workout-title-form"
          :style     "display: inline-flex; gap: 8px;"}
   [:input {:type "text" :name "title" :value title :autofocus true}]
   [:button.btn-primary {:type "submit"} "Save"]])

(defn title-updated-oob [{:keys [id title]}]
  [:<>
   (title-display {:id id :title title})
   [:td {:hx-swap-oob (str "innerHTML:#workout-row-" id " td:nth-child(2)")}
    title]])

(defn detail-drawer [{:keys [id title workout-date sport-type duration-seconds
                             distance-meters avg-power normalized-power tss avg-hr notes]}]
  (let [mins    (quot (or duration-seconds 0) 60)
        dist-km (format "%.1f" (/ (double (or distance-meters 0)) 1000.0))
        if-val  (if normalized-power (format "%.2f" (/ (double normalized-power) 285.0)) "—")]
    [:div
     [:div {:style "display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px;"}
      [:div
       (title-display {:id id :title title})
       [:div {:style "margin-top: 6px;"}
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

(defn upload-form
  ([] (upload-form nil))
  ([error-msg]
   [:form {:id          "fit-upload-form"
           :class       "fit-upload-form"
           :hx-post     "/upload"
           :hx-encoding "multipart/form-data"
           :hx-target   "#fit-upload-form"
           :hx-swap     "outerHTML"}
    [:label {:class "btn-upload"}
     [:span "+ Import .FIT"]
     [:input {:type     "file"
              :name     "fit-file"
              :accept   ".fit"
              :required true
              :onchange "this.form.requestSubmit()"}]]
    [:span {:class "htmx-indicator upload-spinner"} "Parsing..."]
    (when error-msg
      [:span {:class "upload-error"} error-msg])]))

(defn dashboard-section [workouts]
  [:section {:id         "workouts-list"
             :hx-get     "/"
             :hx-select  "#workouts-list"
             :hx-target  "#workouts-list"
             :hx-trigger "workout-uploaded from:body"
             :hx-swap    "outerHTML"}
   [:header {:class "workouts-header"}
    [:h1 "Recent Workouts"]
    (upload-form)]
   ;; ... keep your existing table / empty-state rendering here ...
   ])

