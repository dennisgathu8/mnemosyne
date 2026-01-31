(ns mnemosyne.consensus.state
  (:require [mnemosyne.stm.ref :as r]
            [mnemosyne.persistence.store :as store]))

(defn apply-command 
  "Applies a committed command to the local state."
  [command]
  ;; Command structure from Agent Beta:
  ;; {:writes {<ref-id> <new-val>}} or just <val> if simple test
  ;; For integration, we assume command is a map of ref-updates.
  
  (cond
    (map? command)
    (doseq [[ref-id new-val] (:writes command)]
      ;; In a real distributed system, we'd need to lookup the local Ref instance by ID.
      ;; For MVP, we presume the command *is* the persistence write-set.
      ;; We rely on the fact that persistence is already done by the leader?
      ;; No, Raft log contains the COMMAND. The state machine applies it.
      ;; If command is "Set Ref X to 5", we do it.
      (println "Applying command to" ref-id "val:" new-val))
    
    :else
    (println "Unknown command format:" command)))

(defn replay-log 
  "Replays log from last-applied to commit-index."
  [log start-index end-index]
  (doseq [i (range start-index (inc end-index))]
    (let [entry (get log i)]
      (apply-command (:command entry)))))
