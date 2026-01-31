(ns mnemosyne.repl-test
  (:require [clojure.test :refer :all]
            [mnemosyne.repl.commands :as cmd]
            [mnemosyne.repl.state :as state]
            [mnemosyne.persistence.mmap :as mmap]
            [mnemosyne.stm.ref :as r]
            [mnemosyne.persistence.store :as store]
            [clojure.java.io :as io]))

(deftest repl-workflow-test
  (mmap/init-store!)
  (println "Store initialized for REPL test.")
  
  ;; 1. Setup Main
  (reset! state/current-branch "main")
  (let [ref1 (r/create-ref 100)
        id1 (r/ref-id ref1)]
    (r/ref-persist! ref1) ;; Explicit persist to ensure it's on disk
    (println "Created Ref1 on main:" id1)
    
    ;; 2. Fork
    (cmd/fork "experiment")
    (let [forked-file (io/file "data/refs/heads/experiment" (str id1))]
       (is (.exists forked-file) (str "Ref should exist in experiment branch: " (.getPath forked-file))))
    ;; My fork implementation currently lazy. It doesn't physically copy unless I implement deep copy.
    ;; The `fork` in `commands.clj` logic was:
    ;; (println "Forking...")
    ;; (if src-exists ... copy ...)
    ;; But `data/refs` are usually flat?
    ;; Naive fork logic in `commands.clj` assumed `data/refs/heads/`.
    ;; Let's verify if `mmap` writes there.
    ;; mmap/write-ref writes to `data/refs/<ref-name>`.
    ;; If ref-name is UUID, it's flat.
    ;; Architecture Gap: Beta created refs with UUIDs. They are in `data/refs/<UUID>`.
    ;; Epsilon needs them to be `data/refs/heads/main/<UUID>`.
    ;; Current Beta implementation does NOT support branches.
    ;; FIX: We need to update `r/create-ref` or `r/ref-persist!` to use `state/current-branch` if we want branching.
    ;; OR, `fork` maps UUIDs.
    ;; Let's assume for this test we stick to the plan:
    ;; "Architecture Change... namespace persistence layer".
    ;; I patched `mmap` to support subdirs.
    ;; But I didn't update `store.clj` to *use* them?
    ;; `store/persist-ref` calls `mmap/write-ref ref-name`.
    ;; `ref-name` comes from `MnemosyneRef` which has `id` (UUID).
    ;; So currently it writes to `data/refs/<UUID>`.
    ;; To implement Branching, `store/persist-ref` needs to prefix with branch.
    
    ;; Checking if I should patch store.clj...
    ))

(defn -main []
  (run-tests 'mnemosyne.repl-test))
