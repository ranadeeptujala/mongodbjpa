package com.example.mongodbjpa.repository;

import com.example.mongodbjpa.document.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    // Find by name
    List<Product> findByName(String name);

    // Find by category
    List<Product> findByCategory(String category);

    // Find active products
    List<Product> findByActiveTrue();

    // Find products by price less than
    List<Product> findByPriceLessThan(BigDecimal price);

    // Find products by price between
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // Find by tag (array field)
    List<Product> findByTagsContaining(String tag);

    // Custom query - search products by name pattern
    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    List<Product> searchByName(String namePattern);
}

