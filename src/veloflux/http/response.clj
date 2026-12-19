(ns veloflux.http.response
  (:require [hiccup2.core :as h]))

(defn- render-html
  ([hiccup-body] (render-html hiccup-body ""))
  ([hiccup-body prefix]
   {:status  200
    :headers {"Content-Type" "text/html; charset=utf-8"}
    :body    (str prefix (h/html hiccup-body))}))

(defn html-response [hiccup-body]
  (render-html hiccup-body "<!DOCTYPE html>"))

(defn fragment-response [hiccup-body]
  (render-html hiccup-body))

(defn hx-redirect [url]
  {:status  200
   :headers {"HX-Redirect" url}
   :body    ""})

(defn hx-trigger [response event-name]
  (assoc-in response [:headers "HX-Trigger"] event-name))
