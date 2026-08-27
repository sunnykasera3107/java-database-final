package com.project.code.Model;

import java.util.Optional;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "reviews")
public class Review {

    @NotNull(message = "Customer Id cannot be null")
    private Long customerId;

    @NotNull(message = "Product Id cannot be null")
    private Long productId;

    @NotNull(message = "Store cannot be null")
    private Long storeId;

    @NotNull(message = "Rating cannot be null")
    private Integer rating;

    private Optional<String> comment;

    public Review(Long customerId, Long productId, Long storeId, Integer rating, Optional<String> comment) {
        this.customerId = customerId;
        this.productId = productId;
        this.storeId = storeId;
        this.rating = rating;
        this.comment = comment;
    }
 

}
