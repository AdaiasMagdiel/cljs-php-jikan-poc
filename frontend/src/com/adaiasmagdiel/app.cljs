(ns com.adaiasmagdiel.app
  (:require [reagent.dom.client :as rdom]
            [reagent.core :as r]))

(defonce app-state (r/atom {:items []}))

(defn search-modal [show-modal idx]
  (let [state (r/atom {:query "" :items []})]

    (fn [show-modal idx]
      (when @show-modal
        [:div {:class "absolute bg-black/40 fixed inset-0 flex items-center justify-center"
               :on-click #(reset! show-modal false)}
         [:div {:class "relative w-[80%] max-w-lg aspect-square bg-slate-700 rounded-md fade-in"
                :on-click #(.stopPropagation %)}
          
          [:button {:class "absolute top-2 right-4 text-white active:scale-95 cursor-pointer font-bold text-md"
                    :on-click #(reset! show-modal false)}
           "x"]
          
          [:div {:class "p-2 w-full mt-12"}
           [:input {:class "px-4 py-2 bg-slate-600 w-full rounded-md border border-slate-900 text-white"
                    :placeholder "Search..."
                    :value (:query @state)
                    :on-change #(swap! state assoc :query (-> % .-target .-value))
                    :on-key-down #(
                      when (= (.-key %) "Enter")
                        (println "Iniciando busca por:" (:query @state)))}]]]]))))

(defn card-selector [idx]
  (let [show-modal (r/atom false)]

      (fn []
        [:<>
          [:div {:class "aspect-2/3 w-full"}
            [:button {:class "w-full h-full active:scale-95 text-white cursor-pointer bg-slate-600 rounded-md border-2 border-slate-50/30 border-dashed"
                      :on-click #(reset! show-modal true)}
              "+"]]
          (when @show-modal [search-modal show-modal idx])])))

(defn main-component []
  [:main.bg-slate-900.min-h-screen.flex.items-center.justify-center
    [:div {:class "grid grid-cols-1 md:grid-cols-3 gap-2 w-[80%] max-w-xl"}
      [card-selector 0]
      [card-selector 1]
      [card-selector 2]]])

(defonce root 
  (rdom/create-root (.getElementById js/document "root")))

(defn ^:export init! []
  (rdom/render root [main-component]))

(defn ^:dev/after-load reload! []
  (init!))