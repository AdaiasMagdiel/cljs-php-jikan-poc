(ns com.adaiasmagdiel.app.api
  (:require [cljs-http.client :as http]
            [cljs.core.async :refer [go <!]]))

(def api-base
  "Automatically switches between PHP dev port and production relative paths."
  (if (and (exists? js/window)
           (= (.. js/window -location -port) "8080"))
    "http://localhost:5013" ;; Dev: Shadow-cljs talking to PHP
    ""))                    ;; Prod: Same server, relative path

(defn search-anime
  "Fetches anime data from the API and manages the loading state within the provided atom.
   
   Args:
     state - Reagent atom containing :query, :items, and :loading?
     query - The search string
     page  - Results page number (defaults to 1)"
  ([state query]
   (search-anime state query 1))
  ([state query page]
   (when-not (empty? query)
     ;; Set loading state to true before starting the async request
     (swap! state assoc :loading? true)

     (go
       (let [response (<! (http/get (str api-base "/api/search")
                                    {:query-params {"q" query
                                                    "page" page}}))]
         (if (:success response)
           ;; Update items and turn off loading on success
           (swap! state assoc
                  :items (get-in response [:body :data])
                  :loading? false)

           (do
             (.error js/console "Search failed:" (:body response))
             ;; Ensure loading is turned off even if the request fails
             (swap! state assoc :loading? false))))))))
