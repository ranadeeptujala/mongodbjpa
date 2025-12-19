package com.example.mongodbjpa.controller;

import com.example.mongodbjpa.document.Order;
import com.example.mongodbjpa.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ==================== CRUD Endpoints ====================

    /**
     * Create a new order
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order createdOrder = orderService.createOrder(order);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    /**
     * Get all orders (without joins)
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.findAllOrders());
    }

    /**
     * Get order by ID
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable String id) {
        return orderService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get orders by user ID
     * GET /api/orders/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(orderService.findByUserId(userId));
    }

    // ==================== JOIN Endpoints ====================

    /**
     * ========================================
     * LEFT OUTER JOIN - Orders with User details
     * ========================================
     * GET /api/orders/join/left-outer
     * 
     * Returns ALL orders, even if user doesn't exist
     * User field will be null if no matching user found
     */
    @GetMapping("/join/left-outer")
    public ResponseEntity<List<Document>> getOrdersWithUserLeftOuterJoin() {
        List<Document> results = orderService.findOrdersWithUserLeftOuterJoin();
        return ResponseEntity.ok(results);
    }

    /**
     * ========================================
     * INNER JOIN - Orders with User details
     * ========================================
     * GET /api/orders/join/inner
     * 
     * Returns ONLY orders that have a matching user
     * Orders without valid user are excluded
     */
    @GetMapping("/join/inner")
    public ResponseEntity<List<Document>> getOrdersWithUserInnerJoin() {
        List<Document> results = orderService.findOrdersWithUserInnerJoin();
        return ResponseEntity.ok(results);
    }

    /**
     * ========================================
     * Multiple JOINs - Order + User + Products
     * ========================================
     * GET /api/orders/join/full
     * 
     * Joins orders with users AND products
     */
    @GetMapping("/join/full")
    public ResponseEntity<List<Document>> getOrdersWithUserAndProducts() {
        List<Document> results = orderService.findOrdersWithUserAndProducts();
        return ResponseEntity.ok(results);
    }

    /**
     * ========================================
     * JOIN with WHERE clause
     * ========================================
     * GET /api/orders/join/city/{city}
     * 
     * Get confirmed orders from users in specific city
     */
    @GetMapping("/join/city/{city}")
    public ResponseEntity<List<Document>> getConfirmedOrdersFromCity(@PathVariable String city) {
        List<Document> results = orderService.findConfirmedOrdersFromCity(city);
        return ResponseEntity.ok(results);
    }

    /**
     * ========================================
     * JOIN with GROUP BY (User Order Summary)
     * ========================================
     * GET /api/orders/join/summary
     * 
     * Returns: userId, name, email, orderCount, totalSpent
     * Sorted by totalSpent DESC
     */
    @GetMapping("/join/summary")
    public ResponseEntity<List<Document>> getUserOrderSummary() {
        List<Document> results = orderService.getUserOrderSummary();
        return ResponseEntity.ok(results);
    }

    /**
     * ========================================
     * Self JOIN - Related orders by same user
     * ========================================
     * GET /api/orders/join/related/{orderId}
     * 
     * Find other orders placed by the same user
     */
    @GetMapping("/join/related/{orderId}")
    public ResponseEntity<List<Document>> getRelatedOrders(@PathVariable String orderId) {
        List<Document> results = orderService.findRelatedOrdersBySameUser(orderId);
        return ResponseEntity.ok(results);
    }

    // ==================== Utility Endpoints ====================

    /**
     * Delete order
     * DELETE /api/orders/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Count total orders
     * GET /api/orders/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countOrders() {
        return ResponseEntity.ok(orderService.countOrders());
    }
}

