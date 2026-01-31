(ns mnemosyne.persistence.store
  (:require [mnemosyne.persistence.mmap :as mmap]
            [mnemosyne.persistence.serializer :as ser]
            [clojure.edn :as edn]
            [clojure.walk :as walk]))

(defn- write-blobs! [blobs]
  (doseq [[h bytes] blobs]
    (when-not (mmap/blob-exists? h)
      (mmap/write-blob h bytes))))

(defn persist-val 
  "Persists a value to the content-addressable store. 
   Returns the root hash."
  [val]
  (let [blobs (ser/serialize-val val)
        [root-h _] (peek blobs)]
    (write-blobs! blobs)
    root-h))

(declare restore-val)

(defn- restore-node [node-data]
  (let [{:keys [type children]} node-data
        child-vals (map restore-val children)]
    (case type
      :vector (vec (apply concat child-vals))
      :list   (apply concat child-vals)
      :set    (set (apply concat child-vals))
      :map    (apply hash-map (apply concat child-vals))
      ;; Fallback
      child-vals)))

(defn restore-val 
  "Restores a value from the store given its hash."
  [hash-str]
  (let [bytes (mmap/read-blob hash-str)
        data (edn/read-string (String. bytes "UTF-8"))]
    (if (and (map? data) (:type data) (:children data))
      (restore-node data)
      data)))

;; Injected dependency to avoid cyclic require
;; Ideally this should be passed in, but for MVP we use dynamic lookup or just assume refs are global
;; and branches are managed by metadata.
;; Better: Let's assume store.clj is low level.
;; mnemosyne.stm.ref/ref-persist! is the caller.
;; Let's patch store.clj to allow passing an overrides name?

(defn persist-ref 
  "Persists the state of a Ref/Atom and updates the named reference pointer."
  [ref-obj ref-name]
  (let [root-hash (persist-val @ref-obj)]
    (mmap/write-ref ref-name root-hash)
    root-hash))

(defn restore-ref
  "Restores a value from a named reference pointer."
  [ref-name]
  (when-let [h (mmap/read-ref ref-name)]
    (restore-val h)))
    
;; Alias for user request terminology
(defn persist-root [val]
  (let [h (persist-val val)]
    (mmap/write-ref "root" h)
    h))
