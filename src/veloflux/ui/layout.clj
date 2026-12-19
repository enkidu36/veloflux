(ns veloflux.ui.layout
  (:require [hiccup2.core :as h]
            [veloflux.dev.reload :as dev-reload]
            [veloflux.store :refer [app-ctx]]
            [veloflux.assets.icons :as icons]
            [veloflux.auth.views.landing :refer [landing]]))

(defn nav-link
  "Create navigation page links. 
   Checks the title and sets active class if matches link name. "
  [path name title]
  (let [list-item  (if (= name title) [:li.active] [:li])]
    (conj list-item [:a {:hx-get path :hx-target "body" :hx-replace-url "true"} name])))

(defn header-topbar [title]
  [:header.topbar
      [:nav
       [:li  icons/app-logo]
       [:li [:strong "VELOFLUX"]]
        
       (when @app-ctx
         (h/html 
             (nav-link "/" "Home" title)
           (nav-link "/calendar" "Calendar" title)
           (nav-link "/dashboard" "Dashboard" title)
           (nav-link "/atp" "ATP" title)
           
           
           ;;              (user-menu  (:name @app-ctx))

           [:li icons/messages]
           [:li icons/bell]
           [:li icons/full-screen]))]])

(defn page [title & content]
  [:html {:lang "en"}
   [:head
    [:meta {:charset "utf-8"}]
    [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
    [:title (str title " — VeloFlux")]
    [:link {:rel "stylesheet"
            :href (str "https://googleapis.com"
                       "css2?family=IBM+Plex+Sans:wght@400;500;600;700&family=Inter:wght@400;500;600;700&display=swap")}]
    [:link {:rel "stylesheet" :href "/css/style.css"}]
    [:script {:src "/js/htmx.min.js"}]
    [:script {:src "/js/main.js" :defer true}]
    [:script (h/raw dev-reload/client-script)]]
   [:body
    ;; [:header.topbar
    ;;  [:strong "VELOFLUX"]]
    (header-topbar title)
    [:main.container (landing)]]])
