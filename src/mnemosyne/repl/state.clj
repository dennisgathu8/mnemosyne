(ns mnemosyne.repl.state)

;; The active branch the REPL is pointing to.
;; Defaults to "main".
(def current-branch (atom "main"))

;; The UUID of the root-ref we are tracking?
;; In a real OS, there's a fixed root. We'll verify what that is.
;; For now, commands will look up refs relative to *current-branch*.
