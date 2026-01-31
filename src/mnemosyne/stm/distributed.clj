(ns mnemosyne.stm.distributed)

;; Protocol for the Distributed Logic (Agent Gamma/Delta will implement implementations of this)
(defprotocol IConsensus
  (propose [this log-entry] "Propose a transaction to the cluster")
  (commit [this tx-id] "Commit a transaction locally"))

;; Stub for now
(defrecord NoOpConsensus []
  IConsensus
  (propose [_ _] true)
  (commit [_ _] true))

(def current-consensus (atom (->NoOpConsensus)))
