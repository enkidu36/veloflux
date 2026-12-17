(ns veloflux.routes
  (:require [reitit.ring :as ring]
            [ring.middleware.params :as params]
            [veloflux.workouts.handlers :as workouts]))

(defn app [ds]
  (ring/ring-handler
   (ring/router
    [(workouts/routes ds)]
    {:data {:middleware [params/wrap-params]}})
   (ring/routes
    (ring/create-resource-handler {:path "/"})
    (ring/create-default-handler))))
