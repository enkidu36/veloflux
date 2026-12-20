(ns veloflux.auth.views.landing
  (:require [veloflux.ui.form :as form]))

(def sign-in-fields
  [{:id          "login-email"
    :name        "email"
    :label       "Email"
    :type        "email"
    :placeholder "Enter email address"
    :required    true
    :autofocus   true}])

(def create-profile-fields
  [{:id          "name"
    :name        "name"
    :label       "Full Name"
    :type        "text"
    :placeholder "Enter first name and last name"
    :required    true
    :autofocus   true}
   {:id          "email"
    :name        "email"
    :label       "Email"
    :type        "email"
    :placeholder "Enter email address"
    :required    true}
   {:id          "birthday"
    :name        "birthday"
    :label       "Birthday"
    :type        "date"
    :placeholder "Enter/Select birthday"
    :required    true}])

(defn sign-in-form
  ([] (sign-in-form {}))
  ([{:keys [values errors general-error]}]
   (form/htmx-form
    {:id            "sign-in-form"
     :action        "/login"
     :submit-label  "Sign In"
     :fields        sign-in-fields
     :values        values
     :errors        errors
     :general-error general-error})))

(defn create-profile-form
  ([] (create-profile-form {}))
  ([{:keys [values errors general-error]}]
   (form/htmx-form
    {:id            "create-profile-form"
     :action        "/profile/save"
     :submit-label  "Save Profile"
     :fields        create-profile-fields
     :values        values
     :errors        errors
     :general-error general-error})))

(defn sign-in
  ([] (sign-in {}))
  ([opts]
   [:section#auth-panel.landing-content
    [:h2 "Sign In"]
    (sign-in-form opts)
    [:p.auth-switch
     "Don't have a profile? "
     [:a {:href        "/profile/new"
          :hx-get      "/profile/new"
          :hx-target   "#auth-panel"
          :hx-swap     "outerHTML"
          :hx-push-url "true"}
      "Create a profile"]]]))

(defn create-profile
  ([] (create-profile {}))
  ([opts]
   [:section#auth-panel.landing-content
    [:h2 "Create Profile"]
    (create-profile-form opts)
    [:p.auth-switch
     "Already have a profile? "
     [:a {:href        "/login"
          :hx-get      "/login"
          :hx-target   "#auth-panel"
          :hx-swap     "outerHTML"
          :hx-push-url "true"}
      "Sign in"]]]))

(defn landing
  ([] (landing (sign-in)))
  ([panel]
   [:div.landing
    panel
    [:section.landing-hero ""]]))
