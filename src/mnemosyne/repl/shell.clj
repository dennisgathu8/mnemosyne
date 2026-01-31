(ns mnemosyne.repl.shell
  (:require [mnemosyne.repl.commands :as cmd]
            [mnemosyne.visualizer.visualizer :as viz]
            [clojure.string :as str]
            [lanterna.screen :as screen]))

;; Simple REPL loop for MVP without full TUI input handling complexity
(defn run []
  (println "Welcome to Mnemosyne Shell.")
  (println "Type 'help' for commands.")
  (loop []
    (print (str "mnemosyne:" @mnemosyne.repl.state/current-branch "> "))
    (flush)
    (let [input (read-line)]
      (when input
        (let [parts (str/split input #"\s+")
              command (first parts)
              args (rest parts)]
          (case command
            "exit" (println "Goodbye.")
            "quit" (println "Goodbye.")
            "fork" (apply cmd/fork args)
            "checkout" (apply cmd/checkout args)
            "show" (cmd/show-topology)
            "help" (println "Commands: fork <name>, checkout <name>, show, exit")
            (println "Unknown command:" command))
          (when (not (#{"exit" "quit"} command))
            (recur)))))))

;; Entry point for "Visualizer Mode" (TUI)
(defn main-tui []
  (let [scr (screen/get-screen :swing)] ;; Swing for local window, :text for terminal
    (screen/start scr)
    (try
      (loop []
        (viz/draw-topology scr)
        (Thread/sleep 1000) ;; Refresh rate
        (recur))
      (catch Exception e
        (screen/stop scr)))))
