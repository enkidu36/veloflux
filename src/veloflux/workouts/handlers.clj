(ns veloflux.workouts.handlers
  (:require [clojure.string :as str]
            [honey.sql :as sql]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [ring.middleware.multipart-params :as multipart]
            [veloflux.fit.parser :as fit-parser]
            [veloflux.fit.storage :as fit-storage]
            [veloflux.http.response :as http]
            [veloflux.ui.layout :as ui]
            [veloflux.workouts.db :as wdb]
            [veloflux.workouts.views :as views])
  (:import [java.nio.file Files]
           [java.time LocalDate ZoneId]
           [org.postgresql.util PGobject]))

(defn- streams->jsonb ^PGobject [streams]
  (let [json-str (str "{"
                      (str/join
                       ","
                       (for [[k vs] streams]
                         (str "\"" (name k) "\":["
                              (str/join "," (map #(if (nil? %) "null" %) vs))
                              "]")))
                      "}")]
    (doto (PGobject.)
      (.setType "jsonb")
      (.setValue json-str))))

(defn list-workouts [ds]
  (fn [_req]
    (let [workouts (wdb/list-recent ds 20)]
      (http/html-response
       (ui/page "Dashboard" (views/dashboard-section workouts))))))

(defn show-workout [ds]
  (fn [req]
    (let [id      (parse-long (get-in req [:path-params :id]))
          workout (wdb/find-by-id ds id)]
      (if workout
        (http/fragment-response (views/detail-drawer workout))
        {:status 404 :body "Workout not found"}))))

(defn edit-title [ds]
  (fn [req]
    (let [id      (parse-long (get-in req [:path-params :id]))
          workout (wdb/find-by-id ds id)]
      (if workout
        (http/fragment-response (views/title-edit-form workout))
        {:status 404 :body "Workout not found"}))))

(defn update-title [ds]
  (fn [req]
    (let [id        (parse-long (get-in req [:path-params :id]))
          new-title (get-in req [:form-params "title"])]
      (wdb/update-title! ds id new-title)
      (http/fragment-response (views/title-updated-oob {:id id :title new-title})))))

(defn upload-fit-handler [ds]
  (fn [req]
    (let [user-id   (get-in req [:session :user-id] 1)
          file-info (get-in req [:multipart-params "fit-file"])
          tempfile  (:tempfile file-info)]
      (if-not (and tempfile (.exists tempfile) (pos? (:size file-info 0)))
        (http/fragment-response (views/upload-form "Please choose a valid .fit file."))
        (let [fit-bytes (Files/readAllBytes (.toPath tempfile))
              file-hash (fit-storage/sha256-bytes fit-bytes)
              existing  (jdbc/execute-one!
                         ds
                         (sql/format {:select [:id]
                                      :from   [:workouts]
                                      :where  [:= :file-hash file-hash]}))]
          (if existing
            (http/fragment-response (views/upload-form "This .fit file has already been uploaded."))
            (let [{:keys [session streams]} (fit-parser/parse-fit-bytes fit-bytes)
                  start-instant             (:start-time session)
                  workout-date              (if start-instant
                                              (.toLocalDate (.atZone start-instant (ZoneId/systemDefault)))
                                              (LocalDate/now))]
              (jdbc/with-transaction [tx ds]
                (let [workout (jdbc/execute-one!
                               tx
                               (sql/format
                                {:insert-into :workouts
                                 :values      [{:user-id          user-id
                                                :workout-date     workout-date
                                                :title            (or (:filename file-info) "Cycling Workout")
                                                :sport-type       (:sport-type session)
                                                :created-at       start-instant
                                                :duration-seconds (:duration-seconds session)
                                                :distance-meters  (:distance-meters session)
                                                :avg-power        (:avg-power session)
                                                :normalized-power (:normalized-power session)
                                                :avg-hr           (:avg-hr session)
                                                :tss              (:tss session)
                                                :file-hash        file-hash}]
                                 :returning   [:id]})
                               {:builder-fn rs/as-unqualified-lower-maps})]

                  (jdbc/execute-one!
                   tx
                   (sql/format
                    {:insert-into :workout-telemetry
                     :values      [{:workout-id (:id workout)
                                    :streams    (streams->jsonb streams)}]}))

                  (fit-storage/archive-fit-file! user-id fit-bytes file-hash)))
              (-> (http/fragment-response (views/upload-form))
                  (http/hx-trigger "workout-uploaded")))))))))

(defn routes [ds]
  [["/upload"            {:post {:middleware [multipart/wrap-multipart-params]
                                 :handler    (upload-fit-handler ds)}}]
   ["/workouts/:id"      {:get  {:handler (show-workout ds)}
                          :post {:handler (update-title ds)}}]
   ["/workouts/:id/edit" {:get  {:handler (edit-title ds)}}]])
