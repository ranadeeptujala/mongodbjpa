package com.example.mongodbjpa.service;

import com.example.mongodbjpa.document.Order;
import com.example.mongodbjpa.dto.OrderWithDetails;
import com.example.mongodbjpa.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final MongoTemplate mongoTemplate;

    // ==================== CRUD Operations ====================

    /**
     * Create a new order
     */
    public Order createOrder(Order order) {
        order.setOrderDate(LocalDateTime.now());
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        Order savedOrder = orderRepository.save(order);
        log.info("Order created with ID: {}", savedOrder.getId());
        return savedOrder;
    }

    /**
     * Get all orders
     */
    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Get order by ID
     */
    public Optional<Order> findById(String id) {
        return orderRepository.findById(id);
    }

    /**
     * Get orders by user ID
     */
    public List<Order> findByUserId(String userId) {
        return orderRepository.findByUserId(userId);
    }

    // ==================== JOIN Operations ====================

    /**
     * ========================================
     * LEFT OUTER JOIN Example
     * ========================================
     * 
     * SQL Equivalent:
     * SELECT o.*, u.*
     * FROM orders o
     * LEFT OUTER JOIN users u ON o.user_id = u._id
     * 
     * Returns ALL orders, even if user doesn't exist
     */
    public List<Document> findOrdersWithUserLeftOuterJoin() {
        Aggregation aggregation = newAggregation(
            // LEFT OUTER JOIN with users collection
            lookup("users", "user_id", "_id", "user"),
            
            // Unwind but preserve empty arrays (LEFT JOIN behavior)
            unwind("user", true)  // true = preserveNullAndEmptyArrays
        );

        return mongoTemplate.aggregate(aggregation, "orders", Document.class)
                .getMappedResults();
    }

    /**
     * ========================================
     * INNER JOIN Example
     * ========================================
     * 
     * SQL Equivalent:
     * SELECT o.*, u.*
     * FROM orders o
     * INNER JOIN users u ON o.user_id = u._id
     * 
     * Returns ONLY orders that have a matching user
     */
    public List<Document> findOrdersWithUserInnerJoin() {
        Aggregation aggregation = newAggregation(
            // INNER JOIN with users collection
            lookup("users", "user_id", "_id", "user"),
            
            // Unwind without preserving empty (INNER JOIN - excludes non-matches)
            unwind("user")  // Default: removes documents with no match
        );

        return mongoTemplate.aggregate(aggregation, "orders", Document.class)
                .getMappedResults();
    }

    /**
     * ========================================
     * Multiple Table JOIN (Order + User + Products)
     * ========================================
     * 
     * SQL Equivalent:
     * SELECT o.*, u.first_name, u.email, p.name, p.price
     * FROM orders o
     * LEFT JOIN users u ON o.user_id = u._id
     * LEFT JOIN products p ON o.order_items.product_id = p._id
     */
    public List<Document> findOrdersWithUserAndProducts() {
        Aggregation aggregation = newAggregation(
            // JOIN 1: Left join with users
            lookup("users", "user_id", "_id", "user"),
            unwind("user", true),

            // JOIN 2: Left join order_items with products
            lookup("products", "order_items.product_id", "_id", "products"),

            // Project only needed fields
            project()
                .and("_id").as("orderId")
                .and("total_amount").as("totalAmount")
                .and("status").as("status")
                .and("order_date").as("orderDate")
                .and("user.first_name").as("customerFirstName")
                .and("user.last_name").as("customerLastName")
                .and("user.email").as("customerEmail")
                .and("order_items").as("orderItems")
                .and("products").as("productDetails")
        );

        return mongoTemplate.aggregate(aggregation, "orders", Document.class)
                .getMappedResults();
    }

    /**
     * ========================================
     * JOIN with Filter (WHERE clause)
     * ========================================
     * 
     * SQL Equivalent:
     * SELECT o.*, u.*
     * FROM orders o
     * INNER JOIN users u ON o.user_id = u._id
     * WHERE o.status = 'CONFIRMED' AND u.address.city = 'New York'
     */
    public List<Document> findConfirmedOrdersFromCity(String city) {
        Aggregation aggregation = newAggregation(
            // Filter orders by status first
            match(Criteria.where("status").is("CONFIRMED")),

            // INNER JOIN with users
            lookup("users", "user_id", "_id", "user"),
            unwind("user"),

            // Filter by user's city (after join)
            match(Criteria.where("user.address.city").is(city))
        );

        return mongoTemplate.aggregate(aggregation, "orders", Document.class)
                .getMappedResults();
    }

    /**
     * ========================================
     * JOIN with GROUP BY and Aggregation
     * ========================================
     * 
     * SQL Equivalent:
     * SELECT u._id, u.first_name, u.email, 
     *        COUNT(o._id) as order_count, 
     *        SUM(o.total_amount) as total_spent
     * FROM orders o
     * INNER JOIN users u ON o.user_id = u._id
     * GROUP BY u._id, u.first_name, u.email
     * ORDER BY total_spent DESC
     */
    public List<Document> getUserOrderSummary() {
        Aggregation aggregation = newAggregation(
            // INNER JOIN with users
            lookup("users", "user_id", "_id", "user"),
            unwind("user"),

            // GROUP BY user
            group("user_id")
                .first("user.first_name").as("firstName")
                .first("user.last_name").as("lastName")
                .first("user.email").as("email")
                .count().as("orderCount")
                .sum("total_amount").as("totalSpent"),

            // ORDER BY totalSpent DESC
            sort(org.springframework.data.domain.Sort.Direction.DESC, "totalSpent"),

            // Rename _id to userId for clarity
            project()
                .and("_id").as("userId")
                .and("firstName").as("firstName")
                .and("lastName").as("lastName")
                .and("email").as("email")
                .and("orderCount").as("orderCount")
                .and("totalSpent").as("totalSpent")
        );

        return mongoTemplate.aggregate(aggregation, "orders", Document.class)
                .getMappedResults();
    }

    /**
     * ========================================
     * Self JOIN Example (if needed)
     * ========================================
     * 
     * Find orders and their related orders from same user
     */
    public List<Document> findRelatedOrdersBySameUser(String orderId) {
        Aggregation aggregation = newAggregation(
            // Find the specific order
            match(Criteria.where("_id").is(orderId)),

            // Self-join: Find other orders with same user_id
            lookup("orders", "user_id", "user_id", "relatedOrders"),

            // Remove current order from related orders
            project()
                .and("_id").as("orderId")
                .and("user_id").as("userId")
                .and("total_amount").as("totalAmount")
                .and(ArrayOperators.Filter.filter("relatedOrders")
                    .as("order")
                    .by(ComparisonOperators.Ne.valueOf("$$order._id").notEqualToValue(orderId)))
                .as("otherOrdersBySameUser")
        );

        return mongoTemplate.aggregate(aggregation, "orders", Document.class)
                .getMappedResults();
    }

    // ==================== Helper Methods ====================

    /**
     * Delete order by ID
     */
    public void deleteOrder(String id) {
        orderRepository.deleteById(id);
        log.info("Deleted order with ID: {}", id);
    }

    /**
     * Count total orders
     */
    public long countOrders() {
        return orderRepository.count();
    }
}

