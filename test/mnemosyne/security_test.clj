(ns mnemosyne.security-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [mnemosyne.persistence.serializer :as sz]))

(defn find-source-files []
  (filter #(str/ends-with? (.getName %) ".clj")
          (file-seq (io/file "src/mnemosyne"))))

(defn scan-file-for-tokens [file tokens]
  (let [content (slurp file)]
    (reduce (fn [acc token]
              (if (str/includes? content token)
                (conj acc token)
                acc))
            [] tokens)))

(deftest zero-dynamic-resolution-audit
  (let [forbidden ["(eval " "(read-string " "(resolve "]
        files (find-source-files)]
    (doseq [f files]
      (let [violations (scan-file-for-tokens f forbidden)]
        (is (empty? violations) 
            (str "Security Violation in " (.getName f) ": Found " violations))))))

(deftest deterministic-serialization-audit
  (let [data {:a 1 :b 2 :c #{3 2 1}}
        h1 (sz/sha256 (pr-str data))
        ;; We need to ensure sz/serialize-val produces consistent blobs
        ;; But specifically, does serializer enforce order on maps/sets?
        ;; Let's check serializer implementation via property test
        blob-hashes (map first (sz/serialize-val data))]
    
    (is (seq blob-hashes))
    ;; Running it again should yield exact same structure
    (is (= blob-hashes (map first (sz/serialize-val data))))))

(defn -main []
  (run-tests 'mnemosyne.security-test))
