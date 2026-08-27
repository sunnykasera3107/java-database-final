package com.project.code.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;

@Service
public class ServiceClass {
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    public boolean validateInventory(Inventory inventory) {
        Product product = inventory.getProduct();
        Inventory inventoryExist = inventoryRepository
            .findByProductIdandStoreId(product.getId(), inventory.getStore().getId());
        
        if (inventoryExist == null) {
            return false;
        }
        return true;
    }

    public boolean validateProduct(Product product) {
        Product productExist = productRepository.findByName(product.getName());

        if (productExist == null) {
            return false;
        }

        return true;
    }

    public boolean validateProductId(Long id) {
        Product product = productRepository
            .findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
            
        if (product == null) {
            return false;
        }

        return true;
    }

    public Inventory getInventoryId(Inventory inventory) {
        Product product = inventory.getProduct();
        Inventory inventoryExist = inventoryRepository
            .findByProductIdandStoreId(product.getId(), inventory.getStore().getId());
        
        return inventoryExist;
    }

}
