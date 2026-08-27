package com.project.code.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;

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

        try{
            Boolean isValid = serviceClass.validateProductId(request.getProduct().getId());

            if (isValid) {
                Inventory inventory = inventoryRepository
                    .findByProductIdandStoreId(
                        request.getProduct().getId(), 
                        request.getInventory().getStore().getId()
                    );
                
                if (inventory != null) {
                    inventory.setStockLevel(request.getInventory().getStockLevel());
                    inventoryRepository.save(inventory);
                    return Map.of("message", "Successfully updated product");
                }
            }
        } catch (DataIntegrityViolationException e) {
            System.out.println(e.getMessage());
        }

        return Map.of("message", "No data avaialble");
    }

    @PostMapping
    public Map<String, String> saveInventory(@RequestBody Inventory inventory) {
        try{
            Boolean inventoryExist = serviceClass.validateInventory(inventory);
            if (inventoryExist) {
                return Map.of("message", "Data is already present");
            }
            Inventory newInventory = new Inventory(
                inventory.getProduct(), 
                inventory.getStore(), 
                inventory.getStockLevel()
            );

            inventoryRepository.save(newInventory);
            return Map.of("message", "Data save successfully");

        }catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return Map.of("message", "data is already present");
    }

    @GetMapping("/{storeId}")
    public Map<String, Object> getAllProducts(@PathVariable Long storeId) {
        List<Product> products = productRepository.findProductsByStoreId(storeId);
        return Map.of("products", products);
    }

    @GetMapping("/filter/{category}/{name}/{storeId}")
    public Map<String, Object> getProductName(
        @PathVariable String category,
        @PathVariable String name,
        @PathVariable Long storeId
    ){
        List<Product> products;
        if (category == null) {
            products = productRepository.findByNameLike(storeId, name);
        } else if (name == null) {
            products = productRepository.findByCategoryAndStoreId(storeId, category);
        } else{
            products = productRepository.findByNameAndCategory(storeId, name, category);
        }

        return Map.of("products", products);
    }

    @GetMapping("search/{name}/{storeId}")
    public Map<String, Object> searchProduct(@PathVariable String name, @PathVariable Long storeId) {
        List<Product> products = productRepository.findByNameLike(storeId, name);
        return Map.of("product", products);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> removeProduct(@PathVariable Long productId) {
        Boolean isValid = serviceClass.validateProductId(productId);

        if (isValid) {
            productRepository.deleteById(productId);
            return Map.of("message", "Product deleted successfully");
        }

        return Map.of("message", "Product not present in databse");
    }

    @GetMapping("validate/{quantity}/{storeId}/{productId}")
    public boolean validateQuantity(
        @PathVariable Integer quantity, 
        @PathVariable Long storeId,
        @PathVariable Long productId
    ) {
        Inventory inventory = inventoryRepository.findByProductIdandStoreId(productId, storeId);
        if (inventory.getStockLevel() > quantity) {
            return true;
        }
        return false;
    }
}
