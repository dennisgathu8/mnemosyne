(ns mnemosyne.repl.commands
  (:require [mnemosyne.persistence.store :as store]
            [mnemosyne.persistence.mmap :as mmap]
            [mnemosyne.repl.state :as state]
            [clojure.pprint :refer [pprint]]))

(defn- branch-ref-path [branch ref-id]
  (str "heads/" branch "/" ref-id))

(defn resolve-ref 
  "Returns the hash of a ref in the current branch context."
  [ref-id]
  (let [path (branch-ref-path @state/current-branch ref-id)]
    (mmap/read-ref path)))

(defn fork 
  "Creates a new branch from the current branch state."
  [new-branch-name]
  (let [current @state/current-branch
        src-prefix (str "refs/heads/" current)
        dst-prefix (str "refs/heads/" new-branch-name)
        root-path (java.nio.file.Paths/get "data" (into-array String []))
        src-dir (.resolve root-path src-prefix)
        dst-dir (.resolve root-path dst-prefix)]
    
    (println "Forking" current "->" new-branch-name)
    
    ;; Naive fork: Copy all ref pointers from src branch dir to dst branch dir.
    ;; If we are using flat refs (uuid), we need to organize them.
    ;; MVP Strategy: We just set the *current-branch* atom to new name?
    ;; No, persistence requires physical copy of pointers.
    
    ;; For MVP demo, lets assumes we fork the 'root' pointer specifically if it exists.
    ;; Or we iterate all refs in current branch folder.
    
    (if (.exists (.toFile src-dir))
      (do
        (java.nio.file.Files/walkFileTree src-dir
          (proxy [java.nio.file.SimpleFileVisitor] []
            (preVisitDirectory [dir attrs]
              (let [rel (.relativize src-dir dir)
                    target (.resolve dst-dir rel)]
                (java.nio.file.Files/createDirectories target (into-array java.nio.file.attribute.FileAttribute []))
                java.nio.file.FileVisitResult/CONTINUE))
            (visitFile [file attrs]
              (let [rel (.relativize src-dir file)
                    target (.resolve dst-dir rel)]
                (java.nio.file.Files/copy file target (into-array java.nio.file.CopyOption [java.nio.file.StandardCopyOption/REPLACE_EXISTING]))
                java.nio.file.FileVisitResult/CONTINUE))))
        (println "Fork complete:" new-branch-name))
      (println "Warning: source branch empty"))))

(defn checkout 
  "Switches the current session branch."
  [branch-name]
  (reset! state/current-branch branch-name)
  (println "Switched to branch:" branch-name))

(defn show-topology
  []
  (println "Current Branch:" @state/current-branch)
  (println "Ref Store Size:" (count (file-seq (clojure.java.io/file "data/objects")))))
