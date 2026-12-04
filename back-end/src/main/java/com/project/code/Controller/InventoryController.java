package com.project.code.Controller;

import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    @PutMapping
    public Map<String, String> updateInventory(@RequestBody CombinedRequest request) {
        Product product = request.getProduct();
        Inventory inventory = request.getInventory();

        if (product == null || product.getId() == null || !serviceClass.validateProductId(product.getId())) {
            return message("Invalid product ID");
        }

        if (inventory == null || inventory.getStore() == null) {
            return message("No data available");
        }

        inventory.setProduct(product);
        Inventory existing = serviceClass.getInventoryId(inventory);

        if (existing == null) {
            return message("No data available");
        }

        try {
            existing.setProduct(productRepository.save(product));
            existing.setStockLevel(inventory.getStockLevel());
            inventoryRepository.save(existing);
        } catch (DataIntegrityViolationException e) {
            return message("Error updating inventory: invalid data");
        }

        return message("Inventory updated successfully");
    }

    @PostMapping
    public Map<String, String> saveInventory(@RequestBody Inventory inventory) {
        if (inventory.getProduct() == null || inventory.getStore() == null) {
            return message("Product and store are required");
        }

        if (!serviceClass.validateInventory(inventory)) {
            return message("Inventory already exists");
        }

        try {
            inventoryRepository.save(inventory);
        } catch (DataIntegrityViolationException e) {
            return message("Error saving inventory: invalid data");
        }

        return message("Inventory saved successfully");
    }

    @GetMapping("/{storeId}")
    public Map<String, Object> getAllProducts(@PathVariable Long storeId) {
        List<Product> products = productRepository.findProductsByStoreId(storeId);

        return Map.of("products", withStoreInventory(products, storeId));
    }

    // The front end sends the literal string "null" for an empty filter
    @GetMapping("/filter/{category}/{name}/{storeId}")
    public Map<String, Object> getProductName(@PathVariable String category,
                                              @PathVariable String name,
                                              @PathVariable Long storeId) {
        boolean noCategory = "null".equals(category);
        boolean noName = "null".equals(name);
        List<Product> products;

        if (noCategory && noName) {
            products = productRepository.findProductsByStoreId(storeId);
        } else if (noCategory) {
            products = productRepository.findByNameLike(storeId, name);
        } else if (noName) {
            products = productRepository.findByCategoryAndStoreId(storeId, category);
        } else {
            products = productRepository.findByNameAndCategory(storeId, name, category);
        }

        return Map.of("product", withStoreInventory(products, storeId));
    }

    @GetMapping("/search/{name}/{storeId}")
    public Map<String, Object> searchProduct(@PathVariable String name, @PathVariable Long storeId) {
        List<Product> products = productRepository.findByNameLike(storeId, name);

        return Map.of("product", withStoreInventory(products, storeId));
    }

    @DeleteMapping("/{id}")
    @Transactional // keep the inventory if the product can't be deleted
    public Map<String, String> removeProduct(@PathVariable Long id) {
        if (!serviceClass.validateProductId(id)) {
            return message("Product not found");
        }

        inventoryRepository.deleteByProductId(id);
        productRepository.deleteById(id);

        return message("Product deleted successfully");
    }

    @GetMapping("/validate/{quantity}/{storeId}/{productId}")
    public boolean validateQuantity(@PathVariable Integer quantity,
                                    @PathVariable Long storeId,
                                    @PathVariable Long productId) {
        Inventory inventory = inventoryRepository.findByProductIdAndStoreId(productId, storeId);

        return inventory != null && inventory.getStockLevel() >= quantity;
    }

    // Each product is returned with only its inventory for the requested store
    private List<Product> withStoreInventory(List<Product> products, Long storeId) {
        for (Product product : products) {
            Inventory inventory = inventoryRepository.findByProductIdAndStoreId(product.getId(), storeId);
            product.setInventoryList(List.of(inventory));
        }

        return products;
    }

    private Map<String, String> message(String text) {
        return Map.of("message", text);
    }
}
