(ns veloflux.auth.specs
  (:require [clojure.spec.alpha :as s]
            [veloflux.validation :as v])
  (:import [java.time LocalDate]))

(defn- valid-date-str? [s]
  (try
    (boolean (LocalDate/parse s))
    (catch Exception _ false)))

(s/def :user/name     ::v/non-blank)
(s/def :user/email    ::v/email)
(s/def :user/birthday (s/and ::v/non-blank valid-date-str?))

(s/def ::sign-in-form
  (s/keys :req-un [:user/email]))

(s/def ::create-profile-form
  (s/keys :req-un [:user/name :user/email :user/birthday]))

(def error-messages
  {:user/name     "Please enter your full name."
   :user/email    "Please enter a valid email address."
   :user/birthday "Please enter a valid birthday."})
