(ns veloflux.routes
  (:require [reitit.ring :as ring]
            [ring.middleware.params :as params]
            [veloflux.auth.handlers :as auth]
            [veloflux.dev.reload :as dev-reload]
            [veloflux.workouts.handlers :as workouts]))

(defn app [ds]
  (ring/ring-handler
   (ring/router
    [["/__dev/mtime" {:get {:handler dev-reload/mtime-handler}}]
     (auth/routes ds)
     (workouts/routes ds)]
    {:data {:middleware [params/wrap-params]}})
   (ring/routes
    (ring/create-resource-handler {:path "/"})
    (ring/create-default-handler))))
