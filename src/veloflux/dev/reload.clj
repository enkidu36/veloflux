(ns veloflux.dev.reload
  (:require [clojure.java.io :as io]))

(defn latest-mtime []
  (->> (concat (file-seq (io/file "resources/public"))
               (file-seq (io/file "src")))
       (filter #(.isFile ^java.io.File %))
       (map #(.lastModified ^java.io.File %))
       (reduce max 0)))

(defn mtime-handler [_req]
  {:status  200
   :headers {"Content-Type"  "text/plain"
             "Cache-Control" "no-store"}
   :body    (str (latest-mtime))})

(defn wrap-no-cache [handler]
  (fn [req]
    (some-> (handler req)
            (assoc-in [:headers "Cache-Control"] "no-store, must-revalidate"))))

(def client-script
  "(() => {
     let last = null;
     setInterval(async () => {
       try {
         const res = await fetch('/__dev/mtime', { cache: 'no-store' });
         const cur = await res.text();
         if (last && last !== cur) {
           window.location.reload();
         }
         last = cur;
       } catch (_) {}
     }, 600);
   })();")
