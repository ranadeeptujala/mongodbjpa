package com.example.mongodbjpa.service;

import com.example.mongodbjpa.document.Product;
import com.example.mongodbjpa.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Insert a single product
     */
    public Product insertProduct(Product product) {
        product.setCreatedAt(LocalDateTime.now());
        if (product.getActive() == null) {
            product.setActive(true);
        }
        Product savedProduct = productRepository.save(product);
        log.info("Product inserted with ID: {}", savedProduct.getId());
        return savedProduct;
    }

    /**
     * Insert multiple products (bulk insert)
     */
    public List<Product> insertProducts(List<Product> products) {
        LocalDateTime now = LocalDateTime.now();
        products.forEach(product -> {
            product.setCreatedAt(now);
            if (product.getActive() == null) {
                product.setActive(true);
            }
        });
        List<Product> savedProducts = productRepository.saveAll(products);
        log.info("Inserted {} products", savedProducts.size());
        return savedProducts;
    }

    /**
     * Find product by ID
     */
    public Optional<Product> findById(String id) {
        return productRepository.findById(id);
    }

    /**
     * Find all products
     */
    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Find products by category
     */
    public List<Product> findByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    /**
     * Find active products
     */
    public List<Product> findActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    /**
     * Find products by price range
     */
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    /**
     * Search products by name
     */
    public List<Product> searchByName(String namePattern) {
        return productRepository.searchByName(namePattern);
    }

    /**
     * Find products by tag
     */
    public List<Product> findByTag(String tag) {
        return productRepository.findByTagsContaining(tag);
    }

    /**
     * Update product
     */
    public Product updateProduct(String id, Product updatedProduct) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    existingProduct.setName(updatedProduct.getName());
                    existingProduct.setDescription(updatedProduct.getDescription());
                    existingProduct.setPrice(updatedProduct.getPrice());
                    existingProduct.setCategory(updatedProduct.getCategory());
                    existingProduct.setQuantity(updatedProduct.getQuantity());
                    existingProduct.setTags(updatedProduct.getTags());
                    existingProduct.setActive(updatedProduct.getActive());
                    return productRepository.save(existingProduct);
                })
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    /**
     * Delete product by ID
     */
    public void deleteProduct(String id) {
        productRepository.deleteById(id);
        log.info("Deleted product with ID: {}", id);
    }

    /**
     * Count total products
     */
    public long countProducts() {
        return productRepository.count();
    }
}

