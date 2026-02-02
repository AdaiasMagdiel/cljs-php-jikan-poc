(ns com.adaiasmagdiel.app.components.recommendations)

(defn grid [app-state]
  (let [recs (:recommendations @app-state)]
    (when (seq recs)
      [:div {:class "my-12 p-4 w-full max-w-4xl fade-in"}
       [:h2 {:class "text-2xl text-white font-bold mb-6 text-center"} "Recommended for You"]
       [:div {:class "grid grid-cols-2 md:grid-cols-5 gap-4"}
        (for [rec recs]
          (let [entry (:entry rec)]
            ^{:key (:mal_id entry)}
            [:a {:href (:url entry)
                 :target "_blank"
                 :rel "noopener noreferrer"
                 :class "group bg-slate-800 rounded-lg overflow-hidden border border-slate-700 hover:border-blue-500 transition-all"}
             [:div {:class "relative aspect-2/3 overflow-hidden"}
              [:img {:src (get-in entry [:images :jpg :image_url])
                     :class "w-full h-full object-cover group-hover:scale-110 transition-transform duration-500"}]
              [:div {:class "absolute inset-0 bg-gradient-to-t from-black/80 to-transparent opacity-0 group-hover:opacity-100 transition-opacity flex items-end p-2"}
               [:p {:class "text-white text-xs font-bold"} (:title entry)]]]]))]])))