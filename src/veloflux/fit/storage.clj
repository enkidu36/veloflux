(ns veloflux.fit.storage
  (:require [clojure.java.io :as io])
  (:import [java.security MessageDigest]))

(defn sha256-bytes ^String [^bytes data]
  (let [digest (.digest (MessageDigest/getInstance "SHA-256") data)]
    (apply str (map #(format "%02x" %) digest))))

(defn archive-fit-file! [user-id ^bytes fit-bytes file-hash]
  (let [dest (io/file "data" "fit-archive" (str user-id) (str file-hash ".fit"))]
    (io/make-parents dest)
    (when-not (.exists dest)
      (with-open [out (io/output-stream dest)]
        (.write out fit-bytes)))
    (.getPath dest)))
