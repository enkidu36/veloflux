(ns veloflux.auth.views.landing)

(defn sign-in []
  [:section#auth-panel.landing-content
   [:h2 "Sign In"]
   [:div#form-errors]
   [:form {:hx-post   "/login"
           :hx-target "#form-errors"
           :hx-swap   "innerHTML"}
    [:p
     [:label {:for "login-email"} "Email"]
     [:input {:id          "login-email"
              :name        "email"
              :type        "email"
              :placeholder "Enter email addres"
              :required    "required"
              :autofocus   true}]]
    [:button {:type "submit"} "Sign In"]]
   [:p.auth-switch
    "Don't have a profile? "
    [:a {:href        "/profile/new"
         :hx-get      "/profile/new"
         :hx-target   "#auth-panel"
         :hx-swap     "outerHTML"
         :hx-push-url "true"}
     "Create a profile"]]])

(defn create-profile []
  [:section#auth-panel.landing-content
   [:h2 "Create Profile"]
   [:div#form-errors]
   [:form {:hx-post   "/profile/save"
           :hx-target "#form-errors"
           :hx-swap   "innerHTML"}
    [:p
     [:label {:for "name"} "Full Name"]
     [:input {:id          "name"
              :name        "name"
              :type        "text"
              :placeholder "Enter first name and last name"
              :required    "required"
              :autofocus   true}]]
    [:p
     [:label {:for "email"} "Email"]
     [:input {:id          "email"
              :name        "email"
              :type        "email"
              :placeholder "Enter email address"
              :required    "required"}]]
    [:p
     [:label {:for "birthday"} "Birthday"]
     [:input {:id          "birthday"
              :name        "birthday"
              :type        "date"
              :placeholder "Enter/Select birthday"
              :required    "required"}]]
    [:button {:type "submit"} "Save Profile"]]
   [:p.auth-switch
    "Already have a profile? "
    [:a {:href        "/login"
         :hx-get      "/login"
         :hx-target   "#auth-panel"
         :hx-swap     "outerHTML"
         :hx-push-url "true"}
     "Sign in"]]])

(defn landing
  ([] (landing (sign-in)))
  ([panel]
   [:div.landing
    panel
    [:section.landing-hero ""]]))
