(ns mnemosyne.transport.failure
  (:require [mnemosyne.transport.cluster :as cluster]))

;; Configuration atom: {:drop-rate 0.0 :delay-ms 0}
(def config (atom {:drop-rate 0.0
                   :delay-ms 0}))

(defn configure! [drop-rate delay-ms]
  (reset! config {:drop-rate drop-rate :delay-ms delay-ms}))

(defn wrap-send [original-send-fn]
  (fn [node-id msg]
    (let [{:keys [drop-rate delay-ms]} @config]
      (if (< (rand) drop-rate)
        (do
          (println "CHAOS: Dropped message to" node-id)
          false) ;; Simulate failed send
        (do
          (when (> delay-ms 0)
            (Thread/sleep delay-ms))
          (original-send-fn node-id msg))))))

;; We'll use with-redefs for now, or we can just patch `cluster/send!` dynamically?
;; Better: cluster.clj should ideally support middleware.
;; For MVP, we can provide a `send-with-failure!` that we bind.
