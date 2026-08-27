package com.project.code.Controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.Store;
import com.project.code.Repo.StoreRepository;
import com.project.code.Service.OrderService;

@RestController
@RequestMapping("/store")
public class StoreController {

    @Autowired
    private StoreRepository storeRepository;
    
    @Autowired
    private OrderService orderService;

    @PostMapping
    public Map<String, String> addStore(@RequestBody Store store) {
        storeRepository.save(store);
        return Map.of("message", "Store added successfully");
    }

    @GetMapping("/validate/{storeId}")
    public Boolean validateStore(@PathVariable Long storeId) {
        Optional<Store> storeExist = storeRepository.findById(storeId);
        if (storeExist == null) {
            return false;
        }
        return true;
    }

    @PostMapping("/placeOrder")
    public Map<String, String> placeOrder(@RequestBody PlaceOrderRequestDTO placeorderRequest) {
        try{
            orderService.saveOrder(placeorderRequest);
            return Map.of("message", "Order placed successfully");
        } catch (DataIntegrityViolationException e) {
            System.out.println(e.getMessage());
            return Map.of("message", e.getMessage());
        }
    }
   
}
