(ns com.adaiasmagdiel.app
  (:require [reagent.dom.client :as rdom]
            [reagent.core :as r]
            [com.adaiasmagdiel.app.components.card :as card]))

(defonce app-state (r/atom {:thinking false
                            :selected-items (vec (repeat 3 nil))}))

(defn main-component []
  [:main.bg-slate-900.min-h-screen.flex.items-center.justify-center
   [:div {:class "grid grid-cols-1 md:grid-cols-3 gap-2 w-[80%] max-w-xl"}
    [card/card-selector app-state 0]
    [card/card-selector app-state 1]
    [card/card-selector app-state 2]]])

(defonce root
  (rdom/create-root (.getElementById js/document "root")))

(defn ^:export init! []
  (rdom/render root [main-component]))

(defn ^:dev/after-load reload! []
  (init!))
