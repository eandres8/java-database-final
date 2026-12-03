package com.project.code.Repo;


import com.project.code.Model.Inventory;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;


public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Inventory findByProductIdAndStoreId(Long productId, Long storeId);

    List<Inventory> findByStore_Id(Long storeId);

    @Modifying
    @Transactional // ensure the database is modified correctly
    void deleteByProductId(Long productId);

}
