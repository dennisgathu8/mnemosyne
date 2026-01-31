(ns mnemosyne.consensus-test
  (:require [clojure.test :refer :all]
            [mnemosyne.consensus.raft :as raft]
            [mnemosyne.consensus.log :as log]
            [mnemosyne.persistence.mmap :as mmap]
            [clojure.java.io :as io]))

(deftest raft-basics-test
  (mmap/init-store!)
  
  ;; 1. Initial State
  (is (= :follower (:state @raft/node-state)))
  (is (= 0 (:term @raft/node-state)))
  
  ;; 2. Become Candidate -> Leader (Single Node Cluster)
  (raft/become-candidate)
  (is (= :candidate (:state @raft/node-state)))
  (is (= 1 (:term @raft/node-state)))
  ;; In single node, it should win immediately if we voted for self?
  ;; My minimal implementation doesn't auto-win yet.
  
  (raft/become-leader)
  (is (= :leader (:state @raft/node-state)))
  
  ;; 3. Propose persistence
  (let [cmd {:op :set :key "foo" :val "bar"}]
    (is (raft/propose cmd))
    (let [log (:log @raft/node-state)]
      (is (= 1 (count log)))
      (is (= cmd (:command (first log)))))))

(defn -main []
  (run-tests 'mnemosyne.consensus-test))
