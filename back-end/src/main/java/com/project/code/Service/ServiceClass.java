package com.project.code.Service;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServiceClass {
    private final InventoryRepository inventoryRepository;

    private final ProductRepository productRepository;

    public ServiceClass(InventoryRepository inventoryRepository, ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    boolean validateInventory(Inventory inventory) {
        Inventory inventoryRow = inventoryRepository.findByProductIdAndStoreId(
                inventory.getProduct().getId(),
                inventory.getStore().getId()
        );

        return inventoryRow == null;
    }

    boolean validateProduct(Product product) {
        Product productRow = productRepository.findByName(product.getName());

        return  productRow == null;
    }

    boolean validateProductId(Long id) {
        Product product = productRepository.getById(id);

        return product != null;
    }

    Inventory getInventoryId(Inventory inventory) {
        return inventoryRepository.findByProductIdAndStoreId(
                inventory.getProduct().getId(),
                inventory.getStore().getId()
        );
    }

}
