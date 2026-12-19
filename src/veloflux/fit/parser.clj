(ns veloflux.fit.parser
  (:import [com.garmin.fit Decode MesgBroadcaster
            SessionMesgListener RecordMesgListener]
           [java.io ByteArrayInputStream]))

(defn parse-fit-bytes
  "Parses raw .fit bytes into {:session {...} :streams {...}}."
  [^bytes fit-bytes]
  (let [session     (atom nil)
        timestamps  (transient [])
        watts       (transient [])
        hr          (transient [])
        cadence     (transient [])
        speed       (transient [])
        altitude    (transient [])
        decode      (Decode.)
        broadcaster (MesgBroadcaster. decode)]
    (.addListener broadcaster
      (reify SessionMesgListener
        (onMesg [_ msg]
          (let [sport     (some-> (.getSport msg) str)
                sub-sport (some-> (.getSubSport msg) str)]
            (reset! session
              {:sport-type       sport
               :sub-sport        sub-sport
               :indoor?          (boolean (#{"INDOOR_CYCLING" "VIRTUAL_ACTIVITY"} sub-sport))
               :start-time       (some-> (.getStartTime msg) .getDate .toInstant)
               :duration-seconds (some-> (.getTotalTimerTime msg) int)
               :distance-meters  (.getTotalDistance msg)
               :avg-power        (.getAvgPower msg)
               :normalized-power (.getNormalizedPower msg)
               :avg-hr           (.getAvgHeartRate msg)
               :max-hr           (.getMaxHeartRate msg)
               :avg-cadence      (.getAvgCadence msg)
               :tss              (.getTrainingStressScore msg)})))))
    (.addListener broadcaster
      (reify RecordMesgListener
        (onMesg [_ msg]
          (conj! timestamps (some-> (.getTimestamp msg) .getDate .getTime))
          (conj! watts      (.getPower msg))
          (conj! hr         (.getHeartRate msg))
          (conj! cadence    (.getCadence msg))
          (conj! speed      (.getSpeed msg))
          (conj! altitude   (.getAltitude msg)))))
    
    (with-open [in (ByteArrayInputStream. fit-bytes)]
      (.read decode in broadcaster))
    {:session @session
     :streams {:timestamps (persistent! timestamps)
               :watts      (persistent! watts)
               :hr         (persistent! hr)
               :cadence    (persistent! cadence)
               :speed      (persistent! speed)
               :altitude   (persistent! altitude)}}))
