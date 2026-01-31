(ns mnemosyne.core
  (:require [mnemosyne.persistence.mmap :as mmap]
            [mnemosyne.transport.cluster :as cluster]
            [mnemosyne.consensus.raft :as raft]
            [mnemosyne.repl.shell :as shell]
            [mnemosyne.repl.state :as repl-state]))

(def system-state (atom {}))

(defn start-system! 
  "Initializes and starts all system components."
  [{:keys [node-id port peers]}]
  (println "Starting Mnemosyne Node:" node-id "on port" port)
  
  ;; 1. Persistence
  (mmap/init-store!)
  (println "[OK] Persistence Layer initialized.")
  
  ;; 2. Transport
  (let [server (cluster/start-server! port)]
    (swap! system-state assoc :server server)
    (println "[OK] Transport Layer listening on" port)
    
    ;; Connect to peers
    (doseq [[peer-id peer-addr] peers]
      (let [[host p] (clojure.string/split peer-addr #":")]
        (cluster/connect! peer-id host (Integer/parseInt p)))))
  
  ;; 3. Consensus (Raft)
  ;; Initialize node state
  (swap! raft/node-state assoc :id node-id)
  (println "[OK] Consensus Layer initialized for node" node-id)
  
  ;; 4. REPL / Interface
  (reset! repl-state/current-branch "main")
  (println "[OK] Interface Ready.")
  
  (println "System Started Successfully."))

(defn stop-system! []
  (when-let [server (:server @system-state)]
    (.close server)
    (println "Server stopped."))
  (reset! system-state {}))
