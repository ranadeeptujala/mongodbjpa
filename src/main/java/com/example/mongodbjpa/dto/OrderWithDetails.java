package com.example.mongodbjpa.dto;

import com.example.mongodbjpa.document.Address;
import com.example.mongodbjpa.document.Product;
import com.example.mongodbjpa.document.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO to hold Order with joined User and Product details
 * This is the result of a JOIN operation ($lookup)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderWithDetails {

    private String id;
    private String userId;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime orderDate;
    private Address shippingAddress;

    // Joined User data (from $lookup - like INNER/LEFT JOIN)
    private User user;

    // Order items with joined Product data
    private List<OrderItemWithProduct> orderItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemWithProduct {
        private String productId;
        private Integer quantity;
        private BigDecimal price;
        
        // Joined Product data (from $lookup)
        private Product product;
    }
}

