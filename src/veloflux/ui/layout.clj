(ns veloflux.ui.layout
  (:require [hiccup2.core :as h]))

(defn html-response [hiccup-body]
  {:status  200
   :headers {"Content-Type" "text/html; charset=utf-8"}
   :body    (str "<!DOCTYPE html>" (h/html hiccup-body))})

(defn fragment-response [hiccup-body]
  {:status  200
   :headers {"Content-Type" "text/html; charset=utf-8"}
   :body    (str (h/html hiccup-body))})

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
    [:script {:src "/js/main.js" :defer true}]]
   [:body
    [:header.topbar
     [:strong "VELOFLUX"]]
    [:main.container content]]])
