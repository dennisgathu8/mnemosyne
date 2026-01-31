(ns mnemosyne.consensus.raft
  (:require [mnemosyne.consensus.log :as log]
            [mnemosyne.stm.distributed :as dist]
            [clojure.core.async :as async]))

;; Raft State
(defrecord RaftNode [id state term voted-for log commit-index last-applied])

;; Valid States: :follower, :candidate, :leader

(defprotocol Transport
  (send-rpc [this target method args]))

(def node-state (atom (map->RaftNode {:id "local" 
                                      :state :follower
                                      :term 0
                                      :voted-for nil
                                      :log []
                                      :commit-index 0
                                      :last-applied 0})))

(defn become-candidate []
  (swap! node-state (fn [s] 
                      (assoc s :state :candidate
                             :term (inc (:term s))
                             :voted-for (:id s)))))

(defn become-follower [term]
  (swap! node-state assoc :state :follower :term term :voted-for nil))

(defn become-leader []
  (swap! node-state assoc :state :leader))

(defn handle-request-vote [candidate-term candidate-id last-log-index last-log-term]
  (let [current @node-state]
    (if (> candidate-term (:term current))
      (do 
        (become-follower candidate-term)
        {:term candidate-term :vote-granted true})
      {:term (:term current) :vote-granted false})))

;; Public API for STM Engine
(defn propose [command]
  ;; If leader, append to log and replicate.
  (if (= (:state @node-state) :leader)
    (do
      (let [entry {:term (:term @node-state)
                   :index (count (:log @node-state))
                   :command command}]
        (log/append-entry entry)
        (swap! node-state update :log conj entry)
        (log/save-log-state (:log @node-state))
        true)) ;; Return success (async commit in reality)
    false)) ;; Not leader
