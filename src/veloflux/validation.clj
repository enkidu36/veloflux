(ns veloflux.validation
  (:require [clojure.spec.alpha :as s]
            [clojure.string :as str]))

(s/def ::non-blank (s/and string? #(not (str/blank? %))))
(s/def ::email     (s/and ::non-blank #(re-matches #".+@.+\..+" %)))

(defn normalize-params
  "Converts string keys to keywords and trims string values."
  [params]
  (reduce-kv (fn [acc k v]
               (assoc acc (keyword k) (if (string? v) (str/trim v) v)))
             {}
             params))

(defn validate-form
  "Returns nil if valid, or a map of {field-key \"Error message\"}."
  [spec params error-messages]
  (when-not (s/valid? spec params)
    (->> (s/explain-data spec params)
         ::s/problems
         (reduce (fn [acc {:keys [in via]}]
                   (let [field-key (or (first in) :general-error)
                         msg       (or (some error-messages (reverse via))
                                       "Invalid value.")]
                     (update acc field-key #(or % msg))))
                 {}))))
