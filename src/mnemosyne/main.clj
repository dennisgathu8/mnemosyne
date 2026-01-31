(ns mnemosyne.main
  (:require [mnemosyne.core :as core]
            [mnemosyne.repl.shell :as shell]
            [clojure.string :as str])
  (:gen-class))

(defn parse-args [args]
  ;; Naive arg parser: --id node1 --port 9000 --peers node2:9001,node3:9002
  (let [opts (apply hash-map args)]
    {:node-id (get opts "--id" "node1")
     :port (Integer/parseInt (get opts "--port" "9000"))
     :peers (if-let [p (get opts "--peers")]
              (into {} (map #(let [[n a] (str/split % #":")] [n (str "localhost:" a)]) 
                            (str/split p #",")))
              {})}))

(defn -main [& args]
  (try
    (if (empty? args)
      (println "Usage: java -jar mnemosyne.jar --id <id> --port <port> [--peers <id:port>,...]")
      (let [config (parse-args args)]
        (core/start-system! config)
        ;; Enter REPL
        (shell/run)))
    (catch Exception e
      (println "Startup Error:" (.getMessage e))
      (println "Usage: java -jar mnemosyne.jar --id <id> --port <port> [--peers <id:port>,...]"))))
