# MongoDB JOINs Documentation

## Overview

In MongoDB, **JOINs are performed using the `$lookup` aggregation operator**. Unlike SQL, MongoDB doesn't have native JOIN syntax, but `$lookup` provides similar functionality.

---

## SQL JOIN vs MongoDB $lookup

| SQL JOIN Type | MongoDB Equivalent | Description |
|---------------|-------------------|-------------|
| **INNER JOIN** | `$lookup` + `$unwind` | Returns only matching records |
| **LEFT OUTER JOIN** | `$lookup` + `$unwind` (preserveNullAndEmptyArrays: true) | Returns all records from left, null if no match |
| **RIGHT OUTER JOIN** | Reverse the collections in `$lookup` | Returns all records from right |
| **FULL OUTER JOIN** | Two `$lookup` with `$unionWith` | Returns all records from both |

---

## Collection Schema for JOIN Examples

### Orders Collection (Main Table)
```json
{
  "_id": "order123",
  "user_id": "user456",        // Foreign Key to users
  "order_items": [
    {
      "product_id": "prod789",  // Foreign Key to products
      "quantity": 2,
      "price": 999.99
    }
  ],
  "total_amount": 1999.98,
  "status": "CONFIRMED",
  "order_date": "2025-12-20T10:30:00"
}
```

### Users Collection (Referenced Table)
```json
{
  "_id": "user456",
  "first_name": "John",
  "last_name": "Doe",
  "email": "john@example.com"
}
```

### Products Collection (Referenced Table)
```json
{
  "_id": "prod789",
  "name": "iPhone 15 Pro",
  "price": 999.99
}
```

---

## 1. LEFT OUTER JOIN

**SQL Equivalent:**
```sql
SELECT o.*, u.*
FROM orders o
LEFT OUTER JOIN users u ON o.user_id = u._id
```

**MongoDB Aggregation:**
```javascript
db.orders.aggregate([
  {
    $lookup: {
      from: "users",           // Collection to join
      localField: "user_id",   // Field in orders
      foreignField: "_id",     // Field in users
      as: "user"               // Output array field
    }
  },
  {
    $unwind: {
      path: "$user",
      preserveNullAndEmptyArrays: true  // LEFT JOIN - keeps nulls
    }
  }
])
```

**Spring Data MongoDB:**
```java
@Aggregation(pipeline = {
    "{ $lookup: { from: 'users', localField: 'user_id', foreignField: '_id', as: 'user' } }",
    "{ $unwind: { path: '$user', preserveNullAndEmptyArrays: true } }"
})
List<Order> findAllOrdersWithUserLeftJoin();
```

**Result:**
```json
{
  "_id": "order123",
  "user_id": "user456",
  "total_amount": 1999.98,
  "user": {                    // Joined user data
    "_id": "user456",
    "first_name": "John",
    "last_name": "Doe"
  }
}
```

---

## 2. INNER JOIN

**SQL Equivalent:**
```sql
SELECT o.*, u.*
FROM orders o
INNER JOIN users u ON o.user_id = u._id
```

**MongoDB Aggregation:**
```javascript
db.orders.aggregate([
  {
    $lookup: {
      from: "users",
      localField: "user_id",
      foreignField: "_id",
      as: "user"
    }
  },
  {
    $unwind: "$user"  // INNER JOIN - removes non-matches
  }
])
```

**Spring Data MongoDB:**
```java
@Aggregation(pipeline = {
    "{ $lookup: { from: 'users', localField: 'user_id', foreignField: '_id', as: 'user' } }",
    "{ $unwind: '$user' }"  // No preserveNullAndEmptyArrays = INNER JOIN
})
List<Order> findAllOrdersWithUserInnerJoin();
```

**Key Difference:**
- `$unwind: "$user"` → **INNER JOIN** (removes orders with no matching user)
- `$unwind: { path: "$user", preserveNullAndEmptyArrays: true }` → **LEFT JOIN** (keeps all orders)

---

## 3. Multiple JOINs (Order + User + Products)

**SQL Equivalent:**
```sql
SELECT o.*, u.first_name, u.email, p.name, p.price
FROM orders o
LEFT JOIN users u ON o.user_id = u._id
LEFT JOIN products p ON o.order_items.product_id = p._id
```

**MongoDB Aggregation:**
```javascript
db.orders.aggregate([
  // JOIN 1: Users
  {
    $lookup: {
      from: "users",
      localField: "user_id",
      foreignField: "_id",
      as: "user"
    }
  },
  { $unwind: { path: "$user", preserveNullAndEmptyArrays: true } },
  
  // JOIN 2: Products
  {
    $lookup: {
      from: "products",
      localField: "order_items.product_id",
      foreignField: "_id",
      as: "products"
    }
  }
])
```

**Spring Data MongoDB (using MongoTemplate):**
```java
Aggregation aggregation = newAggregation(
    // JOIN 1: Left join with users
    lookup("users", "user_id", "_id", "user"),
    unwind("user", true),

    // JOIN 2: Left join with products
    lookup("products", "order_items.product_id", "_id", "products"),

    // Project specific fields
    project()
        .and("_id").as("orderId")
        .and("user.first_name").as("customerName")
        .and("user.email").as("customerEmail")
        .and("products").as("productDetails")
);

mongoTemplate.aggregate(aggregation, "orders", Document.class);
```

---

## 4. JOIN with WHERE Clause

**SQL Equivalent:**
```sql
SELECT o.*, u.*
FROM orders o
INNER JOIN users u ON o.user_id = u._id
WHERE o.status = 'CONFIRMED' 
  AND u.address.city = 'New York'
```

**MongoDB Aggregation:**
```javascript
db.orders.aggregate([
  // WHERE clause BEFORE join (efficient)
  { $match: { status: "CONFIRMED" } },
  
  // INNER JOIN
  { $lookup: { from: "users", localField: "user_id", foreignField: "_id", as: "user" } },
  { $unwind: "$user" },
  
  // WHERE clause AFTER join (on joined data)
  { $match: { "user.address.city": "New York" } }
])
```

**Spring Data MongoDB:**
```java
Aggregation aggregation = newAggregation(
    match(Criteria.where("status").is("CONFIRMED")),
    lookup("users", "user_id", "_id", "user"),
    unwind("user"),
    match(Criteria.where("user.address.city").is("New York"))
);
```

---

## 5. JOIN with GROUP BY

**SQL Equivalent:**
```sql
SELECT u._id, u.first_name, u.email,
       COUNT(o._id) as order_count,
       SUM(o.total_amount) as total_spent
FROM orders o
INNER JOIN users u ON o.user_id = u._id
GROUP BY u._id, u.first_name, u.email
ORDER BY total_spent DESC
```

**MongoDB Aggregation:**
```javascript
db.orders.aggregate([
  // INNER JOIN
  { $lookup: { from: "users", localField: "user_id", foreignField: "_id", as: "user" } },
  { $unwind: "$user" },
  
  // GROUP BY
  {
    $group: {
      _id: "$user_id",
      firstName: { $first: "$user.first_name" },
      lastName: { $first: "$user.last_name" },
      email: { $first: "$user.email" },
      orderCount: { $sum: 1 },
      totalSpent: { $sum: "$total_amount" }
    }
  },
  
  // ORDER BY
  { $sort: { totalSpent: -1 } }
])
```

**Spring Data MongoDB:**
```java
Aggregation aggregation = newAggregation(
    lookup("users", "user_id", "_id", "user"),
    unwind("user"),
    group("user_id")
        .first("user.first_name").as("firstName")
        .first("user.email").as("email")
        .count().as("orderCount")
        .sum("total_amount").as("totalSpent"),
    sort(Sort.Direction.DESC, "totalSpent")
);
```

---

## API Endpoints for JOINs

| Endpoint | Join Type | Description |
|----------|-----------|-------------|
| `GET /api/orders/join/left-outer` | LEFT OUTER JOIN | All orders with user (null if no user) |
| `GET /api/orders/join/inner` | INNER JOIN | Only orders with valid user |
| `GET /api/orders/join/full` | Multiple JOINs | Orders + Users + Products |
| `GET /api/orders/join/city/{city}` | JOIN + WHERE | Confirmed orders from city |
| `GET /api/orders/join/summary` | JOIN + GROUP BY | User order statistics |
| `GET /api/orders/join/related/{id}` | SELF JOIN | Related orders by same user |

---

## Testing JOINs

### 1. Create Test Data

```bash
# Create a user first
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test.join@example.com",
    "age": 30
  }'
# Note the returned user ID

# Create an order with that user ID
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER_ID_HERE",
    "orderItems": [
      {"productId": "PRODUCT_ID_HERE", "quantity": 2, "price": 999.99}
    ],
    "totalAmount": 1999.98,
    "status": "CONFIRMED"
  }'
```

### 2. Test LEFT OUTER JOIN

```bash
curl http://localhost:8080/api/orders/join/left-outer
```

### 3. Test INNER JOIN

```bash
curl http://localhost:8080/api/orders/join/inner
```

### 4. Test Full JOIN (Order + User + Products)

```bash
curl http://localhost:8080/api/orders/join/full
```

### 5. Test JOIN with GROUP BY

```bash
curl http://localhost:8080/api/orders/join/summary
```

---

## Key Differences: SQL vs MongoDB JOINs

| Feature | SQL | MongoDB |
|---------|-----|---------|
| Syntax | `JOIN ... ON` | `$lookup` aggregation |
| Performance | Optimized at DB level | Consider data modeling |
| Multiple JOINs | Native support | Chain multiple `$lookup` |
| Nested Data | Requires JOIN | Can embed (no JOIN needed) |
| Best Practice | Normalize data | Consider embedding for frequently accessed data |

---

## When to Use JOINs vs Embedding

### Use JOINs ($lookup) When:
- Data changes frequently independently
- Many-to-many relationships
- Data is large and rarely accessed together
- Need to query the referenced collection separately

### Use Embedding When:
- Data is always accessed together
- One-to-few relationships
- Data doesn't change frequently
- Read performance is critical

**Example:** In this project, `Address` is embedded in `User` (always accessed together), but `Order` references `User` and `Product` (separate entities that change independently).

---

*MongoDB JOINs Documentation - Spring Data MongoDB*

