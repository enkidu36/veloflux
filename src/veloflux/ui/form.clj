(ns veloflux.ui.form)

(defn form-field
  [{:keys [id name label type placeholder required autofocus value error]
    :or   {type "text"}}]
  [:p.form-group {:class (when error "has-error")}
   [:label {:for id} label]
   [:input (cond-> {:id          id
                    :name        name
                    :type        type
                    :value       value
                    :placeholder placeholder}
             required  (assoc :required "required")
             autofocus (assoc :autofocus true)
             error     (assoc :aria-invalid "true"))]
   (when error
     [:small.field-error error])])

(defn htmx-form
  [{:keys [id action submit-label fields values errors general-error]
    :or   {submit-label "Submit"}}]
  (let [wrapper-id (str id "-wrapper")]
    [:div.form-container {:id wrapper-id}
     (when general-error
       [:div.error-banner general-error])
     [:form {:id        id
             :hx-post   action
             :hx-target (str "#" wrapper-id)
             :hx-swap   "outerHTML"
             :novalidate true}
      (for [field fields
            :let [k (keyword (:name field))]]
        (form-field (assoc field
                           :value (get values k)
                           :error (get errors k))))
      [:button {:type "submit"} submit-label]]]))
