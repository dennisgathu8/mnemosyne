(ns mnemosyne.persistence.serializer
  (:require [clojure.edn :as edn]
            [clojure.walk :as walk])
  (:import [java.security MessageDigest]
           [java.nio.charset StandardCharsets]))

(def ^:const chunk-size 32)

(defn sha256 [^String s]
  (let [digest (.digest (MessageDigest/getInstance "SHA-256") (.getBytes s StandardCharsets/UTF_8))]
    (apply str (map (partial format "%02x") digest))))

(defn- serialize-leaf [val]
  (let [content (pr-str val)
        h (sha256 content)]
    [[h (.getBytes content StandardCharsets/UTF_8)]]))

(defn- make-node [children-hashes type]
  (let [node {:type type :children children-hashes}
        content (pr-str node)
        h (sha256 content)]
    [[h (.getBytes content StandardCharsets/UTF_8)]]))

(defn- serialize-tree [items type]
  (if (<= (count items) chunk-size)
    (serialize-leaf (vec items))
    (let [chunks (partition-all chunk-size items)
          children-results (mapv #(serialize-tree % type) chunks)
          child-hashes (mapv ffirst children-results)
          all-blobs (reduce into [] children-results)]
      (loop [current-hashes child-hashes
             blobs all-blobs]
        (if (<= (count current-hashes) chunk-size)
          (let [[root-node] (make-node current-hashes type)]
            (conj blobs root-node))
          (let [groups (partition-all chunk-size current-hashes)
                group-nodes (mapv #(make-node % type) groups)
                next-hashes (mapv ffirst group-nodes)
                new-blobs (reduce into blobs group-nodes)]
            (recur next-hashes new-blobs)))))))

(defn serialize-val [val]
  (cond
    (vector? val) (serialize-tree val :vector)
    (map? val)    (let [sorted-kvs (sort-by first (seq val)) ;; stable sort
                        flat-kvs (apply concat sorted-kvs)]
                    (serialize-tree flat-kvs :map))
    (set? val)    (let [sorted-vals (sort (seq val))]
                    (serialize-tree sorted-vals :set))
    (coll? val)   (serialize-tree val :list) ;; fallback for lists/sequences
    :else         (serialize-leaf val)))
