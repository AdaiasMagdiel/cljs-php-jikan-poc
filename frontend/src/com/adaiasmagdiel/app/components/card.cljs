(ns com.adaiasmagdiel.app.components.card
  (:require [reagent.core :as r]
            [com.adaiasmagdiel.app.components.modal :as modal]
            ["lucide-react" :refer [X Plus Sparkles]]))

(defn card-selector [app-state idx]
  (let [show-modal (r/atom false)]
    (fn []
      (let [item (get-in @app-state [:selected-items idx])]
        [:<>
         [:div {:class "aspect-2/3 w-full overflow-hidden rounded-md"}
          (if (nil? item)
            ;; If no anime selected
            [:button {:class "w-full h-full enabled:active:scale-95 text-white enabled:cursor-pointer bg-slate-600 border-2 border-slate-50/30 border-dashed flex items-center justify-center disabled:opacity-30"
                      :on-click #(reset! show-modal true)
                      :disabled (:thinking @app-state)}
             [:> Plus {:class "w-6 h-6"}]]

            ;; If anime is selected
            [:div.relative.w-full.h-full.group
             [:img {:class ["w-full h-full object-cover shadow-lg"
                            (when-not (:thinking @app-state)
                              "group-hover:scale-115 transition-transform duration-300 ease-in-out")]
                    :src (get-in item [:images :jpg :image_url])}]

             [:button {:class "absolute top-2 right-2 bg-red-500 p-2 rounded-full opacity-0 group-hover:opacity-50 transition-opacity text-white enabled:cursor-pointer font-bold"
                       :on-click #(swap! app-state assoc-in [:selected-items idx] nil)
                       :disabled (:thinking @app-state)}
              [:> X {:class "w-4 h-4"}]]

             ;; Thinking loading feedback overlay
             (when (:thinking @app-state)
               [:div {:class "absolute inset-0 flex items-center justify-center backdrop-blur-md bg-white/5 border border-white/10"}
                [:> Sparkles {:class "w-8 h-8 text-yellow-200 animate-pulse"}]])])]

         (when @show-modal
           [modal/search-modal app-state show-modal idx])]))))
