(ns mnemosyne.transport.protocol
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io])
  (:import [java.io DataInputStream DataOutputStream InputStream OutputStream]))

(defn write-frame 
  "Writes an EDN value as a length-prefixed frame to the output stream."
  [^OutputStream out val]
  (let [s (pr-str val)
        bytes (.getBytes s "UTF-8")
        len (alength bytes)
        dos (DataOutputStream. out)]
    (locking out
      (.writeInt dos len)
      (.write dos bytes 0 len)
      (.flush dos))))

(defn read-frame
  "Reads a length-prefixed EDN frame from the input stream. Blocking."
  [^InputStream in]
  (let [dis (DataInputStream. in)
        len (try (.readInt dis) (catch java.io.EOFException _ nil))]
    (when len
      (let [bytes (byte-array len)]
        (.readFully dis bytes)
        (edn/read-string (String. bytes "UTF-8"))))))
