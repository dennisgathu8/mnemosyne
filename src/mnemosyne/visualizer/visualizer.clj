(ns mnemosyne.visualizer.visualizer
  (:require [mnemosyne.repl.state :as state]
            [mnemosyne.persistence.mmap :as mmap]
            [lanterna.terminal :as terminal]
            [lanterna.screen :as screen]
            [clojure.string :as str]))

;; Using correct namespaces for Lanterna clojure wrapper 0.9.7:
;; lanterna.terminal / lanterna.screen

(defn draw-topology [scr]
  (screen/clear scr)
  (let [[w h] (screen/get-size scr)
        branch @state/current-branch
        refs-dir (clojure.java.io/file "data/refs" (str "heads/" branch))
        files (when (.exists refs-dir) (file-seq refs-dir))]
    
    (screen/put-string scr 0 0 (str "MNEMOSYNE OS v0.1 | Branch: " branch))
    (screen/put-string scr 0 1 (apply str (repeat w "-")))
    
    (let [y-start 3]
       (screen/put-string scr 2 y-start "Memory Topology:")
       (if (and files (seq files))
         (doseq [[idx f] (map-indexed vector (take 10 (filter #(.isFile %) files)))]
           (screen/put-string scr 4 (+ y-start 1 idx) (str "- Ref: " (.getName f))))
         (screen/put-string scr 4 (+ y-start 1) "(No refs found in this branch)"))
       
       (screen/put-string scr 0 (- h 2) "Commands: fork <name>, checkout <name>, exit")))
    
  (screen/redraw scr))
