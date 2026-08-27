package com.project.code.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    @PostMapping
    public Map<String, String> addProduct(@RequestBody Product product) {
        try {
            Boolean isValid = serviceClass.validateProduct(product);

            if (!isValid) {
                productRepository.save(product);
                return Map.of("message", "Product added successfully");
            }

        } catch (DataIntegrityViolationException e) {
            System.out.println(e.getMessage());
        }
        return Map.of("message", "Product already exist");
    }

    @GetMapping("/{id}")
    public Map<String, Object> getProductById(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);

        if (product == null) {
            return Map.of("message", "Product does not exit");
        }

        return Map.of("message", product);
    }

    @PutMapping
    public Map<String, String> updateProduct(@RequestBody Product product) {
        productRepository.save(product);
        return Map.of("message", "Product updated successfully");
    }

    @GetMapping("/category/{name}/{category}")
    public Map<String, Object> filterByCategoryProduct(
        @PathVariable String name, 
        @PathVariable String category
    ) {
        List<Product> products = new ArrayList<>();
        if (name == null) {
            products.addAll(productRepository.findByCategory(category));
        } else  if (category == null) {
            products.add(productRepository.findByName(name));
        } else {
            products.addAll(productRepository.findProductBySubNameAndCategory(name, category));
        }
        return Map.of("product", products);
    }

    @GetMapping
    public Map<String, Object> listProduct() {
        List<Product> products = productRepository
            .findAll();
        
        return Map.of("products", products);
    }

    @GetMapping("/filter/{category}/{storeId}")
    public Map<String, Object> getProductByCategoryAndStoreId(
        @PathVariable String category,
        @PathVariable Long storeId
    ) {
        List<Product> products = productRepository.findProductByCategory(category, storeId);
        return Map.of("products", products);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteProduct(@PathVariable Long id) {
        try {
            boolean isValid = serviceClass.validateProductId(id);

            if (!isValid) {
                return Map.of("message", "Product not found");
            }

            productRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            System.out.println(e.getMessage());
        }
        
        return Map.of("message", "Product deleted successfully");
    }

    @GetMapping("/searchProduct/{name}")
    public Map<String, Object> searchProduct(@PathVariable String name) {
        List<Product> products = productRepository.findProductBySubName(name);
        return Map.of("products", products);
    }
    
}
