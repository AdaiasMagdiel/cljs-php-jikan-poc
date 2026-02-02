(ns com.adaiasmagdiel.app.components.card
  (:require [reagent.core :as r]
            [com.adaiasmagdiel.app.components.modal :as modal]
            ["lucide-react" :refer [Plus]]))

(defn card-selector [idx]
  (let [show-modal (r/atom false)]

    (fn []
      [:<>
       [:div {:class "aspect-2/3 w-full"}
        [:button {:class "w-full h-full active:scale-95 text-white cursor-pointer bg-slate-600 rounded-md border-2 border-slate-50/30 border-dashed flex items-center justify-center"
                  :on-click #(reset! show-modal true)}
         [:> Plus {:class "w-6 h-6"}]]]
       (when @show-modal [modal/search-modal show-modal idx])])))