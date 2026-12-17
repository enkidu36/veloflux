(ns veloflux.workouts.db
  (:require [veloflux.db :as db]))

(defn list-recent [ds limit]
  (db/query! ds {:select   [:id :title :workout-date :duration-seconds :avg-power :tss]
                 :from     [:workouts]
                 :order-by [[:workout-date :desc]]
                 :limit    limit}))

(defn find-by-id [ds id]
  (db/query-one! ds {:select [:*]
                     :from   [:workouts]
                     :where  [:= :id id]}))

(defn update-title! [ds id new-title]
  (db/query-one! ds {:update :workouts
                     :set    {:title new-title}
                     :where  [:= :id id]}))
