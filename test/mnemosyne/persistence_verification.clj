(ns mnemosyne.persistence-verification
  (:require [mnemosyne.persistence.store :as store]
            [mnemosyne.persistence.mmap :as mmap]
            [clojure.test :refer :all]
            [clojure.java.io :as io])
  (:import [java.nio.file Files Paths]))

(defn dir-size [path]
  (if (.exists (io/file path))
    (->> (file-seq (io/file path))
         (filter #(.isFile %))
         (map #(.length %))
         (reduce +))
    0))

(deftest structural-sharing-test
  (mmap/init-store!)
  (println "Store initialized.")
  
  (let [v1 (vec (range 10000))
        t0 (System/nanoTime)
        h1 (store/persist-root v1)
        t1 (System/nanoTime)
        size-v1 (dir-size "data/objects")]
    
    (println (format "Persisted v1 (10k items) in %.2f ms. Root: %s. Size: %d bytes" 
                     (/ (- t1 t0) 1e6) h1 size-v1))
    
    (is (= v1 (store/restore-val h1)) "Restore v1 matches original")
    
    (let [v2 (conj v1 10000)
          t2 (System/nanoTime)
          h2 (store/persist-root v2)
          t3 (System/nanoTime)
          size-v2 (dir-size "data/objects")
          growth (- size-v2 size-v1)]
      
      (println (format "Persisted v2 (10k+1 items) in %.2f ms. Root: %s. Total Size: %d bytes. Growth: %d bytes" 
                       (/ (- t3 t2) 1e6) h2 size-v2 growth))
      
      (is (= v2 (store/restore-val h2)) "Restore v2 matches original")
      
      (is (< growth (* 0.05 size-v1)) 
          (format "Structural sharing check: Growth (%d) should be < 5%% of v1 size (%d)" growth size-v1)))))

(defn -main []
  (run-tests 'mnemosyne.persistence-verification))
