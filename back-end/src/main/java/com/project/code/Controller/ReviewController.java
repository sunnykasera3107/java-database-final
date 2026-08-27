package com.project.code.Controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.Customer;
import com.project.code.Model.Review;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.ReviewRepository;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping("/{storeId}/{productId}")
    public Map<String, Object> findByStoreIdAddProductId(
        @PathVariable Long storeId,
        @PathVariable Long productId
    ) {
        List<Review> reviews = reviewRepository.findByStoreIdAndProductId(storeId, productId);

        List<Review> customerExistReviews = reviews.stream()
            .filter((review) -> {
                Optional<Customer> customer = customerRepository.findById(review.getCustomerId());

                if (customer == null) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());
        
        return Map.of("reviews", customerExistReviews);
    }   
}
