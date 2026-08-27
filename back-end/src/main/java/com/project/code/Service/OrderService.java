package com.project.code.Service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.code.Model.Customer;
import com.project.code.Model.Inventory;
import com.project.code.Model.OrderDetails;
import com.project.code.Model.OrderItem;
import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.Product;
import com.project.code.Model.Store;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.OrderDetailsRepository;
import com.project.code.Repo.OrderItemRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Repo.StoreRepository;

@Service
public class OrderService {
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    public void saveOrder(PlaceOrderRequestDTO placeOrderRequestDTO) {
        Customer customer = getOrCreateCustomer(
            placeOrderRequestDTO.getCustomerEmail(), 
            placeOrderRequestDTO.getCustomerName(),
            placeOrderRequestDTO.getCustomerPhone()
        );

        Store store = getStore(placeOrderRequestDTO.getStoreId());

        OrderDetails orderDetails = new OrderDetails(
            customer,
            store,
            placeOrderRequestDTO.getTotalPrice(),
            LocalDateTime.parse(placeOrderRequestDTO.getDatetime())
        );

        OrderDetails order = orderDetailsRepository.save(orderDetails);

        placeOrderRequestDTO.getPurchaseProduct().forEach(
            (item) -> {
                Product product = productRepository
                    .findById(item.getId())
                    .orElseThrow(
                        () -> new RuntimeException("Product not found")
                    );
                Inventory inventory = inventoryRepository.findByProductIdandStoreId(
                    product.getId(), 
                    store.getId()
                );

                inventory.setStockLevel(inventory.getStockLevel() - item.getQuantity());
                inventoryRepository.save(inventory);

                OrderItem orderItem = new OrderItem(
                    order, 
                    product, 
                    item.getQuantity(),
                    item.getPrice()
                );

                orderItemRepository.save(orderItem);
            }
        );


    }

    public Customer getOrCreateCustomer(String email, String name, String phone) {
        return customerRepository
            .findByEmail(email)
            .orElseGet(() -> {
                Customer newCustomer = new Customer();
                newCustomer.setName(name);
                newCustomer.setEmail(email);
                newCustomer.setPhone(phone);
                return customerRepository.save(newCustomer);
            });
    }

    public Store getStore(Long storeId) {
        return storeRepository
            .findById(storeId)
            .orElseThrow(
                () -> new RuntimeException("Store not found")
            );
    }
   
}
