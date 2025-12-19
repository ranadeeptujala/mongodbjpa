# MongoDB JPA Spring Boot - Project Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Technology Stack](#technology-stack)
3. [Project Architecture](#project-architecture)
4. [MongoDB Collections (Tables)](#mongodb-collections-tables)
5. [Document Schemas](#document-schemas)
6. [API Endpoints](#api-endpoints)
7. [Repository Query Methods](#repository-query-methods)
8. [Code Examples](#code-examples)

---

## Project Overview

This is a **Spring Boot 3.x** application that demonstrates how to use **Spring Data MongoDB** (similar to JPA) with **MongoDB Atlas**. The project showcases CRUD operations, custom queries, embedded documents, and array fields in MongoDB.

### Key Features
- RESTful API for Users and Products
- MongoDB document modeling with embedded objects
- Custom query methods using Spring Data
- Bulk insert operations
- Array field handling (hobbies, tags)
- Automatic timestamp management

---

## Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 | Programming Language |
| Spring Boot | 3.2.1 | Application Framework |
| Spring Data MongoDB | 4.2.1 | MongoDB ORM |
| MongoDB Atlas | - | Cloud Database |
| Lombok | - | Boilerplate Code Reduction |
| Maven | 3.8+ | Build Tool |

---

## Project Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT (REST API)                        │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                         CONTROLLER LAYER                         │
│  ┌─────────────────────┐    ┌─────────────────────────────────┐ │
│  │   UserController    │    │      ProductController          │ │
│  │   /api/users        │    │      /api/products              │ │
│  └─────────────────────┘    └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                          SERVICE LAYER                           │
│  ┌─────────────────────┐    ┌─────────────────────────────────┐ │
│  │    UserService      │    │       ProductService            │ │
│  │  Business Logic     │    │       Business Logic            │ │
│  └─────────────────────┘    └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                        REPOSITORY LAYER                          │
│  ┌─────────────────────┐    ┌─────────────────────────────────┐ │
│  │   UserRepository    │    │      ProductRepository          │ │
│  │ extends MongoRepo   │    │      extends MongoRepository    │ │
│  └─────────────────────┘    └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                      MONGODB ATLAS (Cloud)                       │
│  ┌─────────────────────┐    ┌─────────────────────────────────┐ │
│  │  users collection   │    │     products collection         │ │
│  └─────────────────────┘    └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

---

## MongoDB Collections (Tables)

In MongoDB, **collections** are equivalent to **tables** in relational databases. This project has **2 collections**:

### 1. `users` Collection

Stores user information with embedded address documents.

| Field | Type | Description | Constraints |
|-------|------|-------------|-------------|
| `_id` | ObjectId | Unique identifier (auto-generated) | Primary Key |
| `first_name` | String | User's first name | - |
| `last_name` | String | User's last name | - |
| `email` | String | User's email address | **Unique Index** |
| `age` | Integer | User's age | - |
| `address` | Object | Embedded address document | Nested Object |
| `hobbies` | Array | List of hobbies | String Array |
| `created_at` | DateTime | Record creation timestamp | - |
| `updated_at` | DateTime | Last update timestamp | - |

**Sample Document:**
```json
{
  "_id": "6945a564ac76d23ad9db4607",
  "first_name": "John",
  "last_name": "Doe",
  "email": "john.doe@example.com",
  "age": 30,
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "hobbies": ["Reading", "Gaming", "Traveling"],
  "created_at": "2025-12-20T00:50:04.821",
  "updated_at": "2025-12-20T00:50:04.821"
}
```

---

### 2. `products` Collection

Stores product information with tags as an array field.

| Field | Type | Description | Constraints |
|-------|------|-------------|-------------|
| `_id` | ObjectId | Unique identifier (auto-generated) | Primary Key |
| `name` | String | Product name | - |
| `description` | String | Product description | - |
| `price` | Decimal | Product price | - |
| `category` | String | Product category | - |
| `quantity` | Integer | Stock quantity | - |
| `tags` | Array | Product tags for search | String Array |
| `active` | Boolean | Is product active | Default: true |
| `created_at` | DateTime | Record creation timestamp | - |

**Sample Document:**
```json
{
  "_id": "6945a565ac76d23ad9db460b",
  "name": "iPhone 15 Pro",
  "description": "Latest Apple smartphone with A17 Pro chip",
  "price": 999.99,
  "category": "Electronics",
  "quantity": 50,
  "tags": ["smartphone", "apple", "premium"],
  "active": true,
  "created_at": "2025-12-20T00:50:05.629"
}
```

---

## Document Schemas

### User Document

```java
@Document(collection = "users")    // Maps to 'users' collection
public class User {

    @Id                             // MongoDB ObjectId
    private String id;

    @Field("first_name")            // Maps to 'first_name' in MongoDB
    private String firstName;

    @Indexed(unique = true)         // Creates unique index on email
    private String email;

    private Address address;        // Embedded document (not a reference)

    private List<String> hobbies;   // Array field
}
```

### Address Document (Embedded)

```java
// No @Document annotation - this is embedded inside User
public class Address {
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
}
```

### Product Document

```java
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;
    private BigDecimal price;
    private String category;
    private List<String> tags;      // Array field for tags
    private Boolean active;
}
```

---

## API Endpoints

### User Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/users` | Create a user | User JSON |
| `POST` | `/api/users/bulk` | Create multiple users | User[] JSON |
| `POST` | `/api/users/unique` | Create if email not exists | User JSON |
| `GET` | `/api/users` | Get all users | - |
| `GET` | `/api/users/{id}` | Get user by ID | - |
| `GET` | `/api/users/email/{email}` | Get user by email | - |
| `GET` | `/api/users/firstname/{name}` | Get users by first name | - |
| `GET` | `/api/users/city/{city}` | Get users by city | - |
| `GET` | `/api/users/age?min=18&max=30` | Get users by age range | - |
| `GET` | `/api/users/count` | Count total users | - |
| `PUT` | `/api/users/{id}` | Update user | User JSON |
| `DELETE` | `/api/users/{id}` | Delete user | - |
| `DELETE` | `/api/users` | Delete all users | - |

### Product Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/products` | Create a product | Product JSON |
| `POST` | `/api/products/bulk` | Create multiple products | Product[] JSON |
| `GET` | `/api/products` | Get all products | - |
| `GET` | `/api/products/{id}` | Get product by ID | - |
| `GET` | `/api/products/category/{cat}` | Get products by category | - |
| `GET` | `/api/products/active` | Get active products | - |
| `GET` | `/api/products/price?min=10&max=100` | Get products by price range | - |
| `GET` | `/api/products/search?name=phone` | Search products by name | - |
| `GET` | `/api/products/tag/{tag}` | Get products by tag | - |
| `GET` | `/api/products/count` | Count total products | - |
| `PUT` | `/api/products/{id}` | Update product | Product JSON |
| `DELETE` | `/api/products/{id}` | Delete product | - |

---

## Repository Query Methods

Spring Data MongoDB automatically generates queries from method names:

### UserRepository Methods

```java
// Simple field queries
Optional<User> findByEmail(String email);
List<User> findByFirstName(String firstName);
List<User> findByLastName(String lastName);

// Comparison queries
List<User> findByAgeGreaterThan(Integer age);
List<User> findByAgeBetween(Integer minAge, Integer maxAge);

// Nested field query (address.city)
List<User> findByAddressCity(String city);

// Custom MongoDB query with regex
@Query("{ 'first_name': { $regex: ?0, $options: 'i' } }")
List<User> findByFirstNameContainingIgnoreCase(String firstName);

// Existence check
boolean existsByEmail(String email);
```

### ProductRepository Methods

```java
// Simple field queries
List<Product> findByName(String name);
List<Product> findByCategory(String category);

// Boolean field query
List<Product> findByActiveTrue();

// Price range queries
List<Product> findByPriceLessThan(BigDecimal price);
List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

// Array field query (finds products with specific tag)
List<Product> findByTagsContaining(String tag);

// Custom regex search
@Query("{ 'name': { $regex: ?0, $options: 'i' } }")
List<Product> searchByName(String namePattern);
```

---

## Code Examples

### 1. Insert a Single User

```java
User user = User.builder()
    .firstName("John")
    .lastName("Doe")
    .email("john@example.com")
    .age(30)
    .address(Address.builder()
        .street("123 Main St")
        .city("New York")
        .state("NY")
        .zipCode("10001")
        .country("USA")
        .build())
    .hobbies(Arrays.asList("Reading", "Gaming"))
    .build();

userRepository.save(user);  // Returns user with generated ID
```

### 2. Bulk Insert Users

```java
List<User> users = Arrays.asList(user1, user2, user3);
userRepository.saveAll(users);  // Inserts all at once
```

### 3. Query by Nested Field

```java
// Find all users in New York
List<User> nyUsers = userRepository.findByAddressCity("New York");
```

### 4. Query Array Field

```java
// Find all products with "apple" tag
List<Product> appleProducts = productRepository.findByTagsContaining("apple");
```

### 5. Custom MongoDB Query

```java
// Case-insensitive search
@Query("{ 'name': { $regex: ?0, $options: 'i' } }")
List<Product> searchByName(String pattern);

// Usage: finds "iPhone", "iphone", "IPHONE"
productRepository.searchByName("iphone");
```

### 6. REST API - Insert User (cURL)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane@example.com",
    "age": 25,
    "address": {
      "street": "456 Oak Ave",
      "city": "Los Angeles",
      "state": "CA",
      "zipCode": "90001",
      "country": "USA"
    },
    "hobbies": ["Yoga", "Cooking"]
  }'
```

### 7. REST API - Bulk Insert Products (cURL)

```bash
curl -X POST http://localhost:8080/api/products/bulk \
  -H "Content-Type: application/json" \
  -d '[
    {
      "name": "Samsung Galaxy S24",
      "description": "Android flagship",
      "price": 899.99,
      "category": "Electronics",
      "quantity": 100,
      "tags": ["smartphone", "samsung", "android"]
    },
    {
      "name": "AirPods Pro",
      "description": "Wireless earbuds",
      "price": 249.99,
      "category": "Electronics",
      "quantity": 200,
      "tags": ["earbuds", "apple", "audio"]
    }
  ]'
```

---

## MongoDB vs SQL Terminology

| SQL | MongoDB | This Project |
|-----|---------|--------------|
| Database | Database | testdb |
| Table | Collection | users, products |
| Row | Document | User, Product |
| Column | Field | firstName, email, price |
| Primary Key | _id (ObjectId) | id field |
| Foreign Key | Reference / Embedded | Address (embedded) |
| Index | Index | email (unique) |
| JOIN | Embedded / $lookup | Address embedded in User |

---

## Annotations Reference

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@Document` | Maps class to MongoDB collection | `@Document(collection = "users")` |
| `@Id` | Marks the primary key field | `@Id private String id;` |
| `@Field` | Custom field name in MongoDB | `@Field("first_name")` |
| `@Indexed` | Creates an index | `@Indexed(unique = true)` |
| `@Query` | Custom MongoDB query | `@Query("{ 'name': { $regex: ?0 } }")` |
| `@Repository` | Marks as Spring repository | `@Repository public interface...` |

---

## Running the Project

### From IDE
1. Open `MongodbJpaApplication.java`
2. Click Run button

### From Terminal
```bash
cd /path/to/mongodbjpa
mvn spring-boot:run
```

### Access
- API Base URL: `http://localhost:8080`
- Users API: `http://localhost:8080/api/users`
- Products API: `http://localhost:8080/api/products`

---

## Database Connection

**MongoDB Atlas Connection String Format:**
```
mongodb://username:password@host1:27017,host2:27017,host3:27017/?ssl=true&replicaSet=replicaSetName&authSource=admin
```

**Configuration (application.yml):**
```yaml
spring:
  data:
    mongodb:
      uri: ${MONGODB_URI}
      database: testdb
```

---

*Documentation created for MongoDB JPA Spring Boot Project*

