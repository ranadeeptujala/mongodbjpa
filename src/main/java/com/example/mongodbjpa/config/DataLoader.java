package com.example.mongodbjpa.config;

import com.example.mongodbjpa.document.Address;
import com.example.mongodbjpa.document.Product;
import com.example.mongodbjpa.document.User;
import com.example.mongodbjpa.service.ProductService;
import com.example.mongodbjpa.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Sample data loader - inserts example data on application startup
 * Comment out @Component to disable auto-loading
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserService userService;
    private final ProductService productService;

    @Override
    public void run(String... args) {
        log.info("=== Starting Data Loader ===");

        // Clear existing data (optional - comment out to keep existing data)
        // userService.deleteAllUsers();

        // Check if data already exists
        if (userService.countUsers() == 0) {
            loadSampleUsers();
        } else {
            log.info("Users already exist, skipping user data load");
        }

        if (productService.countProducts() == 0) {
            loadSampleProducts();
        } else {
            log.info("Products already exist, skipping product data load");
        }

        log.info("=== Data Loading Complete ===");
    }

    private void loadSampleUsers() {
        log.info("Inserting sample users...");

        // Example 1: Insert single user with nested address
        User user1 = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .age(30)
                .address(Address.builder()
                        .street("123 Main St")
                        .city("New York")
                        .state("NY")
                        .zipCode("10001")
                        .country("USA")
                        .build())
                .hobbies(Arrays.asList("Reading", "Gaming", "Traveling"))
                .build();

        userService.insertUser(user1);
        log.info("Inserted user: {}", user1.getEmail());

        // Example 2: Bulk insert multiple users
        List<User> users = Arrays.asList(
                User.builder()
                        .firstName("Jane")
                        .lastName("Smith")
                        .email("jane.smith@example.com")
                        .age(25)
                        .address(Address.builder()
                                .street("456 Oak Ave")
                                .city("Los Angeles")
                                .state("CA")
                                .zipCode("90001")
                                .country("USA")
                                .build())
                        .hobbies(Arrays.asList("Cooking", "Yoga"))
                        .build(),

                User.builder()
                        .firstName("Bob")
                        .lastName("Johnson")
                        .email("bob.johnson@example.com")
                        .age(35)
                        .address(Address.builder()
                                .street("789 Pine Rd")
                                .city("Chicago")
                                .state("IL")
                                .zipCode("60601")
                                .country("USA")
                                .build())
                        .hobbies(Arrays.asList("Sports", "Music", "Photography"))
                        .build(),

                User.builder()
                        .firstName("Alice")
                        .lastName("Williams")
                        .email("alice.williams@example.com")
                        .age(28)
                        .address(Address.builder()
                                .street("321 Elm St")
                                .city("New York")
                                .state("NY")
                                .zipCode("10002")
                                .country("USA")
                                .build())
                        .hobbies(Arrays.asList("Art", "Dancing"))
                        .build()
        );

        userService.insertUsers(users);
        log.info("Bulk inserted {} users", users.size());
    }

    private void loadSampleProducts() {
        log.info("Inserting sample products...");

        // Example 1: Insert single product
        Product product1 = Product.builder()
                .name("iPhone 15 Pro")
                .description("Latest Apple smartphone with A17 Pro chip")
                .price(new BigDecimal("999.99"))
                .category("Electronics")
                .quantity(50)
                .tags(Arrays.asList("smartphone", "apple", "premium"))
                .active(true)
                .build();

        productService.insertProduct(product1);
        log.info("Inserted product: {}", product1.getName());

        // Example 2: Bulk insert multiple products
        List<Product> products = Arrays.asList(
                Product.builder()
                        .name("MacBook Pro 16")
                        .description("Powerful laptop for professionals")
                        .price(new BigDecimal("2499.99"))
                        .category("Electronics")
                        .quantity(30)
                        .tags(Arrays.asList("laptop", "apple", "professional"))
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Nike Air Max")
                        .description("Comfortable running shoes")
                        .price(new BigDecimal("149.99"))
                        .category("Footwear")
                        .quantity(100)
                        .tags(Arrays.asList("shoes", "sports", "nike"))
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Sony WH-1000XM5")
                        .description("Premium noise-canceling headphones")
                        .price(new BigDecimal("349.99"))
                        .category("Electronics")
                        .quantity(75)
                        .tags(Arrays.asList("headphones", "sony", "audio"))
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Coffee Maker Pro")
                        .description("Automatic espresso machine")
                        .price(new BigDecimal("299.99"))
                        .category("Home & Kitchen")
                        .quantity(40)
                        .tags(Arrays.asList("coffee", "kitchen", "appliance"))
                        .active(true)
                        .build()
        );

        productService.insertProducts(products);
        log.info("Bulk inserted {} products", products.size());
    }
}

