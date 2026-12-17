(ns veloflux.workouts.handlers
  (:require [veloflux.ui.layout :as ui]
            [veloflux.workouts.db :as wdb]
            [veloflux.workouts.views :as views]))

(defn list-workouts [ds]
  (fn [_req]
    (let [workouts (wdb/list-recent ds 20)]
      (ui/html-response
       (ui/page "Dashboard" (views/dashboard-section workouts))))))

(defn show-workout [ds]
  (fn [req]
    (let [id      (parse-long (get-in req [:path-params :id]))
          workout (wdb/find-by-id ds id)]
      (if workout
        (ui/fragment-response (views/detail-drawer workout))
        {:status 404 :body "Workout not found"}))))

(defn edit-title [ds]
  (fn [req]
    (let [id      (parse-long (get-in req [:path-params :id]))
          workout (wdb/find-by-id ds id)]
      (if workout
        (ui/fragment-response (views/title-edit-form workout))
        {:status 404 :body "Workout not found"}))))

(defn update-title [ds]
  (fn [req]
    (let [id        (parse-long (get-in req [:path-params :id]))
          new-title (get-in req [:form-params "title"])]
      (wdb/update-title! ds id new-title)
      (ui/fragment-response (views/title-updated-oob {:id id :title new-title})))))

(defn routes [ds]
  [["/"                  {:get  {:handler (list-workouts ds)}}]
   ["/workouts/:id"      {:get  {:handler (show-workout ds)}
                          :post {:handler (update-title ds)}}]
   ["/workouts/:id/edit" {:get  {:handler (edit-title ds)}}]])
