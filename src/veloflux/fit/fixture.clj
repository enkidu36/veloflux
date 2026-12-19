(ns veloflux.fit.fixture
  (:require [clojure.java.io :as io])
  (:import [com.garmin.fit DateTime File FileEncoder Fit$ProtocolVersion
            FileIdMesg RecordMesg SessionMesg Sport SubSport]
           [java.util Date]))

(defn write-sample-cycling-fit!
  "Generates a 5-minute (300s) cycling .fit file at `path` for testing."
  [path]
  (io/make-parents path)
  (let [start-ms (- (System/currentTimeMillis) (* 300 1000))
        encoder  (FileEncoder. (io/file path) Fit$ProtocolVersion/V2_0)]
    ;; 1. File ID message (required first message in every FIT file)
    (.write encoder
      (doto (FileIdMesg.)
        (.setType File/ACTIVITY)
        (.setManufacturer (int 1)) ; Garmin
        (.setProduct (int 3121))   ; Edge 530
        (.setTimeCreated (DateTime. (Date. start-ms)))))

    ;; 2. 300 1Hz Record messages
    (dotimes [sec 300]
      (let [t (DateTime. (Date. (+ start-ms (* sec 1000))))]
        (.write encoder
          (doto (RecordMesg.)
            (.setTimestamp t)
            (.setPower (int (+ 240 (mod sec 30))))
            (.setHeartRate (short (+ 148 (quot sec 20))))
            (.setCadence (short 92))
            (.setSpeed (float 9.5))))))

    ;; 3. Session summary message
    (.write encoder
      (doto (SessionMesg.)
        (.setSport Sport/CYCLING)
        (.setSubSport SubSport/ROAD)
        (.setStartTime (DateTime. (Date. start-ms)))
        (.setTotalTimerTime (float 300.0))
        (.setTotalDistance (float 2850.0))
        (.setAvgPower (int 255))
        (.setNormalizedPower (int 258))
        (.setAvgHeartRate (short 155))))

    (.close encoder)
    path))
