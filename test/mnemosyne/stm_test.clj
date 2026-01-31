(ns mnemosyne.stm-test
  (:require [clojure.test :refer :all]
            [mnemosyne.stm.ref :as r]
            [mnemosyne.stm.transaction :as tx]
            [mnemosyne.persistence.mmap :as mmap]
            [mnemosyne.persistence.store :as store]))

(deftest test-stm-persistence
  (mmap/init-store!)
  (println "Store initialized for STM test.")
  
  (let [ref1 (r/create-ref 0)
        id1 (r/ref-id ref1)]
    
    (println "Created Ref 1:" id1)
    
    (testing "Transaction isolation"
      (tx/m-dosync
        (tx/m-ref-set ref1 100)
        (is (= 100 (tx/m-deref ref1)) "In-tx value should be 100")
        (is (= 0 (r/current-val ref1)) "Out-of-tx value should still be 0")))
        
    (testing "Durability"
      (tx/m-dosync
        (tx/m-alter ref1 inc))
      
      (is (= 101 (r/current-val ref1)) "InMemory value updated")
      
      ;; Verify Disk
      (let [restored-h (mmap/read-ref (str id1))
            restored-val (store/restore-val restored-h)]
        (is (= 101 restored-val) "Disk value matches committed value")))))

(defn -main []
  (run-tests 'mnemosyne.stm-test))
