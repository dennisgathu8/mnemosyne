(ns mnemosyne.transport-test
  (:require [clojure.test :refer :all]
            [mnemosyne.transport.cluster :as cluster]
            [mnemosyne.transport.failure :as failure]
            [clojure.core.async :as async :refer [<!! timeout]]))

(deftest local-loopback-test
  ;; 1. Start Server on port 9999
  (let [server (cluster/start-server! 9999)]
    (println "Server started.")
    
    ;; 2. Connect client "node-b" to localhost:9999
    (let [sock (cluster/connect! "node-b" "localhost" 9999)]
      (is (some? sock))
      
      ;; 3. Send message from Client (us) via the sock connection?
      ;; `connect!` stores sock in `clients`. `send!` uses it.
      ;; Wait, `cluster/start-server!` puts INCOMING messages to `inbox`.
      ;; If we send TO node-b, we are sending OUT.
      ;; To test loopback, we need another node process?
      ;; OR we strictly test:
      ;; Node A listens 9999.
      ;; We connect *as* Node A to... Node B? No, Node B connects to Node A.
      ;; Let's simulate Node B logic in a thread or just raw socket.
      
      ;; Simpler: Use `cluster/connect!` to connect to OURSELF?
      (cluster/connect! "self" "localhost" 9999)
      
      ;; Send to "self"
      (cluster/send! "self" {:type :ping :payload "hello"})
      
      ;; Expect in inbox
      (let [val (async/alt!! 
                  cluster/inbox ([v] v)
                  (async/timeout 1000) :timeout)]
        (is (= "hello" (-> val :payload)))
        (is (= :ping (-> val :type))))
      
      (.close sock)
      (.close server))))

(defn -main []
  (run-tests 'mnemosyne.transport-test))
