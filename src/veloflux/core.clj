(ns veloflux.core
  (:require [ring.adapter.jetty :as jetty]
            [veloflux.db :as db]
            [veloflux.routes :as routes])
  (:gen-class))

(defonce system (atom nil))

(defn make-handler [ds dev?]
  (if dev?
    (let [wrap-reload   (requiring-resolve 'ring.middleware.reload/wrap-reload)
          wrap-no-cache (requiring-resolve 'veloflux.dev.reload/wrap-no-cache)
          dev-handler   (fn [req] ((routes/app ds) req))]
      (-> dev-handler
          (wrap-reload {:dirs ["src"]})
          (wrap-no-cache)))
    (routes/app ds)))


(defn start!
  ([] (start! false))
  ([dev?]
   (let [ds     (db/start-pool!)
         port   (parse-long (or (System/getenv "PORT") "3000"))
         server (jetty/run-jetty (make-handler ds dev?)
                                 {:port port :join? false})]
     (reset! system {:ds ds :server server})
     (println (str "VeloFlux running at http://localhost:" port
                   (when dev? " (dev auto-reload enabled)"))))))

(defn stop! []
  (when-let [{:keys [ds server]} @system]
    (.stop server)
    (db/stop-pool! ds)
    (reset! system nil)
    (println "VeloFlux stopped.")))

(defn -main [& [mode]]
  (start! (= mode "dev"))
  (.addShutdownHook (Runtime/getRuntime) (Thread. stop!)))
