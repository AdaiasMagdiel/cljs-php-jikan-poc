(ns com.adaiasmagdiel.app.api
  (:require [cljs-http.client :as http]
            [cljs.core.async :refer [go <!]]))

(def api-base
  "Automatically switches between PHP dev port and production relative paths."
  (if (and (exists? js/window)
           (= (.. js/window -location -port) "8080"))
    "http://localhost:5013" ;; Dev: Shadow-cljs talking to PHP
    ""))                    ;; Prod: Same server, relative path

(defn ^:export search-anime
  "Fetches anime data from the API based on a query string and page number.
   Updates the local state atom with the results."
  ([state query]
   (search-anime state query 1))
  ([state query page]
   (go (let [response (<! (http/get (str api-base "/api/search")
                                    {:query-params {"q" query
                                                    "page" page}}))]
         (if (:success response)
           (swap! state assoc :items (get-in response [:body :data]))
           (.error js/console "Search failed:" (:body response)))))))