(ns mnemosyne.persistence.mmap
  (:require [clojure.java.io :as io])
  (:import [java.nio.file Files Paths StandardOpenOption CopyOption StandardCopyOption LinkOption]
           [java.nio.charset StandardCharsets]
           [java.io File]))

(def ^:const root-path "data")

(defn init-store! []
  (Files/createDirectories (Paths/get root-path (into-array String [])) (into-array java.nio.file.attribute.FileAttribute []))
  (Files/createDirectories (Paths/get (str root-path "/objects") (into-array String [])) (into-array java.nio.file.attribute.FileAttribute []))
  (Files/createDirectories (Paths/get (str root-path "/refs") (into-array String [])) (into-array java.nio.file.attribute.FileAttribute [])))

(defn get-blob-path [hash-str]
  ;; Git style: objects/ab/cdef123...
  (let [prefix (subs hash-str 0 2)
        suffix (subs hash-str 2)
        dir (Paths/get (str root-path "/objects/" prefix) (into-array String []))]
    (when-not (Files/exists dir (into-array LinkOption []))
      (Files/createDirectories dir (into-array java.nio.file.attribute.FileAttribute [])))
    (.resolve dir suffix)))

(defn blob-exists? [hash-str]
  (Files/exists (get-blob-path hash-str) (into-array LinkOption [])))

(defn write-blob [hash-str content-bytes]
  (let [path (get-blob-path hash-str)
        tmp-path (Paths/get (str path ".tmp") (into-array String []))]
    (when-not (blob-exists? hash-str)
      ;; Write to tmp then atomic rename
      (Files/write tmp-path content-bytes (into-array StandardOpenOption [StandardOpenOption/CREATE StandardOpenOption/TRUNCATE_EXISTING]))
      (Files/move tmp-path path (into-array CopyOption [StandardCopyOption/ATOMIC_MOVE])))))

(defn read-blob [hash-str]
  (Files/readAllBytes (get-blob-path hash-str)))

(defn write-ref [ref-name hash-str]
  (let [path (Paths/get (str root-path "/refs/" ref-name) (into-array String []))
        parent (.getParent path)
        tmp-path (Paths/get (str path ".tmp") (into-array String []))]
    (when parent
      (Files/createDirectories parent (into-array java.nio.file.attribute.FileAttribute [])))
    (Files/write tmp-path (.getBytes hash-str StandardCharsets/UTF_8) (into-array StandardOpenOption [StandardOpenOption/CREATE StandardOpenOption/TRUNCATE_EXISTING]))
    (Files/move tmp-path path (into-array CopyOption [StandardCopyOption/ATOMIC_MOVE]))))

(defn read-ref [ref-name]
  (let [path (Paths/get (str root-path "/refs/" ref-name) (into-array String []))]
    (if (Files/exists path (into-array LinkOption []))
      (String. (Files/readAllBytes path) StandardCharsets/UTF_8)
      nil)))
