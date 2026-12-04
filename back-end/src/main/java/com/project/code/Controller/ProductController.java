package com.project.code.Controller;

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

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product")
public class ProductController {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ServiceClass serviceClass;

    @Autowired
    private InventoryRepository inventoryRepository;

    @PostMapping
    public Map<String, String> addProduct(@RequestBody Product product) {
        if (!serviceClass.validateProduct(product)) {
            return message("Product already exists");
        }

        try {
            productRepository.save(product);
        } catch (DataIntegrityViolationException e) {
            return message("Error adding product: SKU must be unique and all fields are required");
        }

        return message("Product added successfully");
    }

    @GetMapping("/product/{id}")
    public Map<String, Object> getProductbyId(@PathVariable Long id) {
        // singletonMap accepts null, which the front end reads as "not found"
        return Collections.singletonMap("products", productRepository.findById(id).orElse(null));
    }

    @PutMapping
    public Map<String, String> updateProduct(@RequestBody Product product) {
        try {
            productRepository.save(product);
        } catch (DataIntegrityViolationException e) {
            return message("Error updating product: invalid data");
        }

        return message("Product updated successfully");
    }

    // The front end sends the literal string "null" for an empty filter
    @GetMapping("/category/{name}/{category}")
    public Map<String, Object> filterbyCategoryProduct(@PathVariable String name,
                                                       @PathVariable String category) {
        boolean noName = "null".equals(name);
        boolean noCategory = "null".equals(category);
        List<Product> products;

        if (noName && noCategory) {
            products = productRepository.findAll();
        } else if (noName) {
            products = productRepository.findByCategory(category);
        } else if (noCategory) {
            products = productRepository.findProductBySubName(name);
        } else {
            products = productRepository.findProductBySubNameAndCategory(name, category);
        }

        return Map.of("products", products);
    }

    @GetMapping
    public Map<String, Object> listProduct() {
        return Map.of("products", productRepository.findAll());
    }

    @GetMapping("/filter/{category}/{storeid}")
    public Map<String, Object> getProductbyCategoryAndStoreId(@PathVariable String category,
                                                              @PathVariable Long storeid) {
        return Map.of("product", productRepository.findProductByCategory(category, storeid));
    }

    @DeleteMapping("/{id}")
    @Transactional // keep the inventory if the product can't be deleted
    public Map<String, String> deleteProduct(@PathVariable Long id) {
        if (!serviceClass.validateProductId(id)) {
            return message("Product not found");
        }

        inventoryRepository.deleteByProductId(id);
        productRepository.deleteById(id);

        return message("Product deleted successfully");
    }

    @GetMapping("/searchProduct/{name}")
    public Map<String, Object> searchProduct(@PathVariable String name) {
        return Map.of("products", productRepository.findProductBySubName(name));
    }

    private Map<String, String> message(String text) {
        return Map.of("message", text);
    }
}
