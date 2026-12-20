(ns veloflux.ui.home)

(defn home-section [{:keys [name current-ftp weight-kg max-hr]} recent-workouts]
  [:section.home-dashboard
   [:header.home-header
    [:h1 (str "Welcome back, " name)]
    (when (or (nil? current-ftp) (nil? weight-kg) (nil? max-hr))
      [:p.notice-banner
       "Complete your athlete baseline (FTP, weight, max HR) for accurate power zones. "
       [:a {:href "/profile"} "Update Profile"]])]

   [:div.home-cards
    [:div.card
     [:h3 "Athlete Baseline"]
     [:ul
      [:li "FTP: " [:span.numeric (or current-ftp "Not set")]]
      [:li "Weight: " [:span.numeric (if weight-kg (str weight-kg " kg") "Not set")]]
      [:li "Max HR: " [:span.numeric (or max-hr "Not set")]]]]

    [:div.card
     [:h3 "Quick Actions"]
     [:p
      [:a.btn-primary {:href "/workouts"} "View Workouts"]]]]])
