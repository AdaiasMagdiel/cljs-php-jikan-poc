(ns com.adaiasmagdiel.app
  (:require [reagent.dom.client :as rdom]
            [reagent.core :as r]
            [cljs-http.client :as http]
            [cljs.core.async :refer [go <!]]))

(defonce app-state (r/atom {:selected-items (vec (repeat 3 nil))}))

(def api-base
  "Automatically switches between PHP dev port and production relative paths."
  (if (and (exists? js/window)
           (= (.. js/window -location -port) "8080"))
    "http://localhost:5013" ;; Dev: Shadow-cljs talking to PHP
    ""))                    ;; Prod: Same server, relative path

(defn api-search
  "Fetches anime data from the API based on a query string and page number.
   Updates the local state atom with the results."
  ([state query]
   (api-search state query 1))
  ([state query page]
   (go (let [response (<! (http/get (str api-base "/api/search")
                                    {:query-params {"q" query
                                                    "page" page}}))]
         (if (:success response)
           (swap! state assoc :items (get-in response [:body :data]))
           (.error js/console "Search failed:" (:body response)))))))

(defn search-modal [show-modal idx]
  (let [state (r/atom {:query "" :items [] :loading? false})]
    (fn []
      (when @show-modal
        [:div {:class "absolute bg-black/40 fixed inset-0 flex items-center justify-center z-50"
               :on-click #(reset! show-modal false)}
         [:div {:class "relative w-[90%] max-w-2xl h-[80vh] bg-slate-700 rounded-md fade-in flex flex-col"
                :on-click #(.stopPropagation %)}

          ;; Close Button
          [:button {:class "absolute top-2 right-4 text-white active:scale-95 cursor-pointer font-bold text-xl z-10"
                    :on-click #(reset! show-modal false)}
           "×"]

          ;; Search Header
          [:div {:class "p-4 border-b border-slate-600"}
           [:input {:class "px-4 py-2 bg-slate-600 w-full rounded-md border border-slate-900 text-white focus:outline-none focus:ring-2 focus:ring-blue-500"
                    :placeholder "Search anime (e.g. Death Note)..."
                    :auto-focus true
                    :value (:query @state)
                    :on-change #(swap! state assoc :query (-> % .-target .-value))
                    :on-key-down #(when (= (.-key %) "Enter")
                                    (api-search state (:query @state)))}]]

          ;; Results Grid
          [:div {:class "p-4 overflow-y-auto flex-1 custom-scrollbar"}
           (if (:loading? @state)
             [:p {:class "text-white text-center mt-10"} "Searching..."]
             [:div {:class "grid grid-cols-2 md:grid-cols-3 gap-4"}
              (for [anime (:items @state)]
                ^{:key (:mal_id anime)}
                [:div {:class "bg-slate-800 rounded overflow-hidden hover:ring-2 hover:ring-blue-400 cursor-pointer transition-all shadow-lg"
                       :on-click #(do (println "Selected:" (:title anime))
                                      (reset! show-modal false))}
                 [:img {:src (get-in anime [:images :jpg :image_url])
                        :class "w-full h-40 object-cover"}]
                 [:div {:class "p-2"}
                  [:p {:class "text-white text-xs font-bold truncate"} (:title anime)]
                  [:p {:class "text-slate-400 text-[10px]"} (:type anime)]]])])]]]))))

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