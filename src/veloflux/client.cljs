(ns veloflux.client
  (:require [goog.dom :as gdom]
            [goog.dom.classlist :as classlist]
            [goog.events :as events]))

(defn ^:export init []
  (events/listen js/document "click"
    (fn [^js e]
      ;; Toggle helper
      (when-let [btn (.closest (.-target e) "[data-toggle]")]
        (let [target-id (.getAttribute btn "data-toggle")]
          (when-let [el (gdom/getElement target-id)]
            (classlist/toggle el "is-hidden"))))

      ;; Close slideout drawer by clearing its children
      (when-let [close-btn (.closest (.-target e) "[data-close-drawer]")]
        (let [drawer-id (.getAttribute close-btn "data-close-drawer")]
          (when-let [drawer (gdom/getElement drawer-id)]
            (gdom/removeChildren drawer))))))

  ;; Pressing Escape also closes the slideout drawer
  (events/listen js/document "keydown"
    (fn [^js e]
      (when (= "Escape" (.-key e))
        (when-let [drawer (gdom/getElement "workout-detail")]
          (gdom/removeChildren drawer))))))
