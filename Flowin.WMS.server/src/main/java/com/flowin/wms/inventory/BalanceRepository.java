package com.flowin.wms.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BalanceRepository extends JpaRepository<Balance, Integer> {
    Balance getBySkuId(Integer skuId);
//    @Query("update Balance b")
//    Integer increaseCountById(Integer id, Integer count);
}
