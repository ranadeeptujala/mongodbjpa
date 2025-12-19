package com.example.mongodbjpa.repository;

import com.example.mongodbjpa.document.Order;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    // Find orders by user ID
    List<Order> findByUserId(String userId);

    // Find orders by status
    List<Order> findByStatus(String status);

    /**
     * ========================================
     * LEFT OUTER JOIN using $lookup
     * ========================================
     * 
     * This is equivalent to SQL:
     * SELECT o.*, u.* 
     * FROM orders o 
     * LEFT OUTER JOIN users u ON o.user_id = u._id
     * 
     * $lookup performs a LEFT OUTER JOIN by default
     * - Returns all orders even if user doesn't exist
     * - User field will be empty array [] if no match
     */
    @Aggregation(pipeline = {
        "{ $lookup: { from: 'users', localField: 'user_id', foreignField: '_id', as: 'user' } }",
        "{ $unwind: { path: '$user', preserveNullAndEmptyArrays: true } }"  // LEFT JOIN (keeps nulls)
    })
    List<Order> findAllOrdersWithUserLeftJoin();

    /**
     * ========================================
     * INNER JOIN using $lookup + $match
     * ========================================
     * 
     * This is equivalent to SQL:
     * SELECT o.*, u.* 
     * FROM orders o 
     * INNER JOIN users u ON o.user_id = u._id
     * 
     * We filter out orders where user is null (INNER JOIN behavior)
     */
    @Aggregation(pipeline = {
        "{ $lookup: { from: 'users', localField: 'user_id', foreignField: '_id', as: 'user' } }",
        "{ $unwind: '$user' }"  // INNER JOIN (removes if no match)
    })
    List<Order> findAllOrdersWithUserInnerJoin();

    /**
     * ========================================
     * INNER JOIN with specific user ID
     * ========================================
     */
    @Aggregation(pipeline = {
        "{ $match: { 'user_id': ?0 } }",
        "{ $lookup: { from: 'users', localField: 'user_id', foreignField: '_id', as: 'user' } }",
        "{ $unwind: '$user' }"
    })
    List<Order> findOrdersByUserIdWithUserDetails(String oderId);

    /**
     * ========================================
     * Multiple JOINs - Order with User and Products
     * ========================================
     * 
     * Complex join equivalent to SQL:
     * SELECT o.*, u.*, p.*
     * FROM orders o
     * LEFT JOIN users u ON o.user_id = u._id
     * LEFT JOIN products p ON o.order_items.product_id = p._id
     */
    @Aggregation(pipeline = {
        // First lookup: Join with users collection
        "{ $lookup: { from: 'users', localField: 'user_id', foreignField: '_id', as: 'user' } }",
        "{ $unwind: { path: '$user', preserveNullAndEmptyArrays: true } }",
        
        // Second lookup: Join order_items with products
        "{ $lookup: { from: 'products', localField: 'order_items.product_id', foreignField: '_id', as: 'products' } }"
    })
    List<Order> findAllOrdersWithUserAndProducts();
}

