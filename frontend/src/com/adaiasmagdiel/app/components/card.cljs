(ns com.adaiasmagdiel.app.components.card
  (:require [reagent.core :as r]
            [com.adaiasmagdiel.app.components.modal :as modal]
            ["lucide-react" :refer [X Plus]]))

(defn card-selector [app-state idx]
  (let [show-modal (r/atom false)]
    (fn []
      (let [item (get-in @app-state [:selected-items idx])]
        [:<>
         [:div {:class "aspect-2/3 w-full overflow-hidden rounded-md"}
          (if (nil? item)
            ;; If no anime selected
            [:button {:class "w-full h-full active:scale-95 text-white cursor-pointer bg-slate-600 border-2 border-slate-50/30 border-dashed flex items-center justify-center"
                      :on-click #(reset! show-modal true)
                      :disabled (:thinking @app-state)}
             [:> Plus {:class "w-6 h-6"}]]

            ;; If anime is selected
            [:div.relative.w-full.h-full.group
             [:img {:class "w-full h-full object-cover shadow-lg"
                    :src (get-in item [:images :jpg :image_url])}]

             [:button {:class "absolute top-2 right-2 bg-red-500 p-2 rounded-full opacity-0 group-hover:opacity-50 transition-opacity text-white cursor-pointer font-bold"
                       :on-click #(swap! app-state assoc-in [:selected-items idx] nil)}
              [:> X {:class "w-4 h-4"}]]])]

         (when @show-modal
           [modal/search-modal app-state show-modal idx])]))))