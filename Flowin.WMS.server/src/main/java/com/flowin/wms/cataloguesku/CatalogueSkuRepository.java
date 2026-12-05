package com.flowin.wms.cataloguesku;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CatalogueSkuRepository extends JpaRepository<CatalogueSku, Integer>
{
    @Query("select cs.isActive from CatalogueSku cs where cs.skuCode = :skuId")
    Boolean getIsActiveById(Integer skuId);
}
