(ns mnemosyne.stm.ref
  (:require [mnemosyne.persistence.store :as store]
            [clojure.pprint :as pp]
            [mnemosyne.repl.state :as state]))

(defprotocol IMnemosyneRef
  (ref-id [this] "Returns the unique persistence ID of the ref")
  (current-val [this] "Returns the current in-memory value")
  (set-val! [this val] "Update the in-memory value (internal use only)"))

(defrecord MnemosyneRef [id state]
  IMnemosyneRef
  (ref-id [_] id)
  (current-val [_] @state)
  (set-val! [_ val] (reset! state val))

  clojure.lang.IDeref
  (deref [this]
    ;; If we are in a transaction, we might need to return the in-transaction value
    ;; For MVP, we'll assume consumers use explicit accessor or current-val inside tx
    @state)

  java.lang.Object
  (toString [this]
    (str "#<MnemosyneRef " id ": " (pr-str @state) ">")))

(defn create-ref 
  "Creates a new persisted ref. 
   If ID exists on disk, loads it. Otherwise initializes with val."
  ([id initial-val]
   (let [branch @state/current-branch
         namespaced-id (if branch 
                         (str "heads/" branch "/" id)
                         (str id))
         loaded (store/restore-ref namespaced-id)]
     (->MnemosyneRef id (atom (or loaded initial-val)))))
  ([initial-val]
   (create-ref (java.util.UUID/randomUUID) initial-val)))

(defn ref-persist! 
  "Force persist the ref's current state to disk."
  [m-ref]
  (let [branch @state/current-branch
        namespaced-id (if branch 
                        (str "heads/" branch "/" (:id m-ref))
                        (str (:id m-ref)))]
    (store/persist-ref (:state m-ref) namespaced-id)))
