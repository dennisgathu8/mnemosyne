(ns mnemosyne.transport.cluster
  (:require [mnemosyne.transport.protocol :as proto]
            [clojure.core.async :as async :refer [>! <! go chan put!]]
            [clojure.java.io :as io])
  (:import [java.net ServerSocket Socket]))

(def clients (atom {})) ;; Map of node-id -> Socket
(def inbox (chan 100))  ;; Incoming messages

(defn handle-connection [^Socket sock]
  (go
    (try
      (let [in (.getInputStream sock)]
        (loop []
          (let [msg (proto/read-frame in)]
            (when msg
              (>! inbox msg)
              (recur)))))
      (catch Exception e
        (println "Connection error:" (.getMessage e))
        (.close sock)))))

(defn start-server! [port]
  (let [server (ServerSocket. port)]
    (println "Cluster listening on port" port)
    (go
      (loop []
        (let [client (.accept server)]
          (handle-connection client)
          (recur))))
    server))

(defn connect! [node-id host port]
  (try
    (let [sock (Socket. host port)]
      (swap! clients assoc node-id sock)
      (println "Connected to peer:" node-id)
      sock)
    (catch Exception e
      (println "Failed to connect to" node-id ":" (.getMessage e))
      nil)))

(defn send! [node-id msg]
  (if-let [sock (get @clients node-id)]
    (try
      (proto/write-frame (.getOutputStream sock) msg)
      true
      (catch Exception e
        (println "Send failed to" node-id)
        false))
    (println "Unknown peer:" node-id)))

(defn broadcast! [msg]
  (doseq [node-id (keys @clients)]
    (send! node-id msg)))
