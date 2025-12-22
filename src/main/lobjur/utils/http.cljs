(ns lobjur.utils.http
  (:refer-clojure :exclude [get update])
  (:require
   ["gjs.gi.Soup" :as Soup]
   ["gjs.gi.Gio" :as Gio]
   ["gjs.byteArray" :as ByteArray]))

(js* "~{}._promisify(~{}.Session.prototype, 'send_and_read_async', 'send_and_read_finish')", Gio, Soup)

(def session (new Soup/Session #js {:user-agent "lobjur"}))
(defn get-raw [url & {:as options}]
  (let [full-url (if (:params options)
                   (str url "?" (Soup/form_encode_hash
                                  (clj->js
                                   (into {}
                                         (map
                                          (fn [[k v]] [(name k) (str v)])
                                          (:params options))))))
                   url)]
    (-> (.send_and_read_async
         session
         (Soup/Message.new "GET" full-url)
         0
         nil))))
(defn get [url & {:as options}]
  (-> (get-raw url options)
      (.then (comp
              ByteArray/toString
              ByteArray/fromGBytes))))
