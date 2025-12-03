package com.mwu.eshopv1.repository;

import com.mwu.eshopv1.entity.ProductInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductInventoryRepository  extends JpaRepository<ProductInventory, Long> {
    Optional<ProductInventory> findByInventoryCnt(Long inventoryCnt);
}
