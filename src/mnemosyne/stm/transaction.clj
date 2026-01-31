(ns mnemosyne.stm.transaction
  (:require [mnemosyne.stm.ref :as r]
            [mnemosyne.persistence.store :as store])
  (:import [java.util.concurrent.locks ReentrantLock]))

(def ^:dynamic *current-tx* nil)

;; Global lock for this MVP to ensure serializability of commits (WAL-like)
;; In a real distributed system, we'd use fine-grained locking or Raft.
(def ^:private global-commit-lock (ReentrantLock.))

(defrecord Transaction [id read-log write-log created-at])

(defn running? [] (some? *current-tx*))

(defn begin-tx []
  (map->Transaction {:id (java.util.UUID/randomUUID)
                     :read-log (atom {})
                     :write-log (atom {})
                     :created-at (System/currentTimeMillis)}))

(defn m-ref-set [ref val]
  (if (running?)
    (swap! (:write-log *current-tx*) assoc ref val)
    (throw (IllegalStateException. "No transaction running"))))

(defn m-alter [ref f & args]
  (if (running?)
    (let [old-val (or (get @(:write-log *current-tx*) ref)
                      (r/current-val ref))
          new-val (apply f old-val args)]
      (swap! (:write-log *current-tx*) assoc ref new-val)
      new-val)
    (throw (IllegalStateException. "No transaction running"))))

(defn m-deref [ref]
  (if (running?)
    (or (get @(:write-log *current-tx*) ref)
        (r/current-val ref))
    (r/current-val ref)))

(defn commit! [tx]
  (let [writes @(:write-log tx)]
    (when (not-empty writes)
      (try
        (.lock global-commit-lock)
        ;; 1. Validate (Skipped for naive global lock model)
        ;; 2. Persist to Disk (WAL / New State)
        ;; In Mnemosyne, we persist the *state* of the refs.
        
        ;; Optimisation: We could persist in parallel, but for safety in MVP we do serial.
        (doseq [[ref val] writes]
          ;; We persist the VALUE to the store, get the hash
          (let [root-hash (store/persist-val val)]
            ;; Then we update the ref pointer on disk
            (store/persist-ref (atom val) (str (r/ref-id ref)))))
            
        ;; 3. Update Memory
        (doseq [[ref val] writes]
          (r/set-val! ref val))
          
        (finally
          (.unlock global-commit-lock))))))

(defmacro m-dosync [& body]
  `(binding [*current-tx* (begin-tx)]
     (let [ret# (do ~@body)]
       (commit! *current-tx*)
       ret#)))
