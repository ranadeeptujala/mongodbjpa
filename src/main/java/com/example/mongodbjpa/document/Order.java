package com.example.mongodbjpa.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Order Document - Demonstrates relationships/joins in MongoDB
 * 
 * This collection stores references to users and products (not embedded)
 * to demonstrate JOIN operations using $lookup
 */
@Document(collection = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    private String id;

    /**
     * Reference to User (like a Foreign Key in SQL)
     * Stores the user's ID, not the entire user document
     */
    @Field("user_id")
    private String userId;

    /**
     * List of order items with product references
     */
    @Field("order_items")
    private List<OrderItem> orderItems;

    @Field("total_amount")
    private BigDecimal totalAmount;

    private String status;  // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED

    @Field("order_date")
    private LocalDateTime orderDate;

    @Field("shipping_address")
    private Address shippingAddress;

    // ========== Inner class for Order Items ==========
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        
        @Field("product_id")
        private String productId;  // Reference to Product
        
        private Integer quantity;
        
        private BigDecimal price;  // Price at time of order
    }
}

