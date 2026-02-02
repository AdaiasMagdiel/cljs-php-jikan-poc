(ns com.adaiasmagdiel.app
  (:require [reagent.dom.client :as rdom]
            [reagent.core :as r]
            [com.adaiasmagdiel.app.api :as api]
            [com.adaiasmagdiel.app.components.card :as card]
            [com.adaiasmagdiel.app.components.recommendations :as recommendations]))


(defonce app-state (r/atom {:thinking false
                            :selected-items (vec (repeat 3 nil))
                            :recommendations []}))

(defn main-component []
  [:main {:class
          ["bg-slate-900 min-h-screen flex flex-col items-center justify-center "
           (when (pos? (count (:recommendations @app-state))) "pt-12")]}
   [:div {:class "grid grid-cols-3 md:grid-cols-3 gap-2 w-[80%] max-w-xl"}
    [card/card-selector app-state 0]
    [card/card-selector app-state 1]
    [card/card-selector app-state 2]]
   [recommendations/grid app-state]])

(add-watch app-state :recommendation-engine
           (fn [_ _ old-state new-state]
             (let [old-items (:selected-items old-state)
                   new-items (:selected-items new-state)]
               ;; Only act if the items actually changed
               (when (not= old-items new-items)
                 (if (some nil? new-items)
                   ;; If there's a nil, clear recommendations
                   (swap! app-state assoc :recommendations [])
                   ;; If all slots are filled, fetch!
                   (api/fetch-recommendations app-state))))))

(defonce root
  (rdom/create-root (.getElementById js/document "root")))

(defn ^:export init! []
  (rdom/render root [main-component]))

(defn ^:dev/after-load reload! []
  (init!))
