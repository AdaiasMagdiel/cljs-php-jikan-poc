(ns com.adaiasmagdiel.app.components.modal
  (:require [reagent.core :as r]
            [com.adaiasmagdiel.app.api :as api]
            ["lucide-react" :refer [X LoaderCircle]]))

(defn search-modal [app-state show-modal idx]
  (let [state (r/atom {:query "" :items [] :loading? false})]
    (fn []
      (when @show-modal
        [:div {:class "absolute bg-black/40 fixed inset-0 flex items-center justify-center z-50"
               :on-click #(reset! show-modal false)}
         [:div {:class "relative w-[90%] max-w-2xl h-[80vh] bg-slate-700 rounded-md fade-in flex flex-col"
                :on-click #(.stopPropagation %)}

          ;; Close Button
          [:button {:class "absolute top-4 right-4 text-white active:scale-95 cursor-pointer font-bold text-xl z-10"
                    :on-click #(reset! show-modal false)}
           [:> X {:class "w-6 h-6"}]]

          ;; Search Header
          [:div {:class "p-4 border-b border-slate-600 mt-10"}
           [:input {:class "px-4 py-2 bg-slate-600 w-full rounded-md border border-slate-900 text-white focus:outline-none focus:ring-2 focus:ring-blue-500"
                    :placeholder "Search anime (e.g. Death Note)..."
                    :auto-focus true
                    :value (:query @state)
                    :on-change #(swap! state assoc :query (-> % .-target .-value))
                    :on-key-down #(when (= (.-key %) "Enter")
                                    (api/search-anime state (:query @state)))}]]

          ;; Results Grid
          [:div {:class "p-4 overflow-y-auto flex-1 custom-scrollbar"}
           (if (:loading? @state)
             [:> LoaderCircle {:class "animate-spin text-white mx-auto w-8 h-8"}]
             [:div {:class "grid grid-cols-2 md:grid-cols-3 gap-4"}
              (for [anime (:items @state)]
                ^{:key (:mal_id anime)}
                [:div {:class "bg-slate-800 rounded overflow-hidden hover:ring-2 hover:ring-blue-400 cursor-pointer transition-all shadow-lg"
                       :on-click #(do (reset! show-modal false)
                                      (swap! app-state assoc-in [:selected-items idx] anime))}
                 [:img {:src (get-in anime [:images :jpg :image_url])
                        :class "w-full h-40 object-cover"}]
                 [:div {:class "p-2"}
                  [:p {:class "text-white text-xs font-bold truncate"} (:title anime)]
                  [:p {:class "text-slate-400 text-[10px]"} (:type anime)]]])])]]]))))
