(ns mnemosyne.consensus.log
  (:require [mnemosyne.persistence.store :as store]
            [mnemosyne.persistence.mmap :as mmap]
            [clojure.edn :as edn]))

;; Log Entry Structure:
;; {:term <int> :index <int> :command <any>}

(defn append-entry 
  "Persists a log entry and returns its hash."
  [entry]
  ;; Use store logic to handle CAS serialization
  (store/persist-val entry))

(defn get-entry
  "Retrieves a log entry by hash."
  [hash-str]
  (store/restore-val hash-str))

(defn save-log-state [log-vector]
  ;; Persist the vector of log entries (or hashes)
  (let [root-hash (store/persist-val log-vector)]
    (mmap/write-ref "consensus/log" root-hash)))

(defn load-log-state []
  (let [log-hash (mmap/read-ref "consensus/log")]
    (if log-hash
      (store/restore-val log-hash)
      [])))
