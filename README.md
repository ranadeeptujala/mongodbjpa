# MongoDB JPA Spring Boot Project

A Spring Boot 3.x project with MongoDB (Spring Data MongoDB) using Java 21.

## Prerequisites

- Java 21
- Maven 3.8+
- MongoDB Atlas account (or local MongoDB)

## Configuration

This project uses environment variables for sensitive configuration (credentials are NOT stored in version control).

### Option 1: Environment Variables (Recommended)

Set the following environment variables before running:

```bash
export MONGODB_URI="mongodb+srv://username:password@cluster.mongodb.net/?appName=yourapp"
export MONGODB_DATABASE="testdb"
```

### Option 2: Create Local application.yml

Copy the example file and add your credentials:

```bash
cp src/main/resources/application.yml.example src/main/resources/application.yml
```

Then edit `application.yml` with your MongoDB connection string.

**⚠️ Important:** The `application.yml` file is in `.gitignore` - never commit credentials to version control!

## Running the Application

```bash
# Build the project
mvn clean install

# Run with environment variables
MONGODB_URI="mongodb+srv://user:pass@cluster.mongodb.net" mvn spring-boot:run

# Or if you've created application.yml
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Users

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create a new user |
| POST | `/api/users/bulk` | Create multiple users |
| POST | `/api/users/unique` | Create user if email doesn't exist |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users/email/{email}` | Get user by email |
| GET | `/api/users/firstname/{firstName}` | Get users by first name |
| GET | `/api/users/city/{city}` | Get users by city |
| GET | `/api/users/age?min=18&max=30` | Get users by age range |
| GET | `/api/users/count` | Count total users |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |
| DELETE | `/api/users` | Delete all users |

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a new product |
| POST | `/api/products/bulk` | Create multiple products |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/category/{category}` | Get products by category |
| GET | `/api/products/active` | Get active products |
| GET | `/api/products/price?min=10&max=100` | Get products by price range |
| GET | `/api/products/search?name=phone` | Search products by name |
| GET | `/api/products/tag/{tag}` | Get products by tag |
| GET | `/api/products/count` | Count total products |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

## Sample API Calls

### Insert a User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "age": 30,
    "address": {
      "street": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "country": "USA"
    },
    "hobbies": ["Reading", "Gaming"]
  }'
```

### Bulk Insert Users

```bash
curl -X POST http://localhost:8080/api/users/bulk \
  -H "Content-Type: application/json" \
  -d '[
    {
      "firstName": "Jane",
      "lastName": "Smith",
      "email": "jane.smith@example.com",
      "age": 25
    },
    {
      "firstName": "Bob",
      "lastName": "Johnson",
      "email": "bob.johnson@example.com",
      "age": 35
    }
  ]'
```

### Insert a Product

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15 Pro",
    "description": "Latest Apple smartphone",
    "price": 999.99,
    "category": "Electronics",
    "quantity": 50,
    "tags": ["smartphone", "apple", "premium"],
    "active": true
  }'
```

### Get All Users

```bash
curl http://localhost:8080/api/users
```

### Get Users by City

```bash
curl http://localhost:8080/api/users/city/New%20York
```

### Search Products

```bash
curl "http://localhost:8080/api/products/search?name=iPhone"
```

## Project Structure

```
src/main/java/com/example/mongodbjpa/
├── MongodbJpaApplication.java       # Main application class
├── config/
│   └── DataLoader.java              # Sample data loader (runs on startup)
├── controller/
│   ├── UserController.java          # User REST endpoints
│   └── ProductController.java       # Product REST endpoints
├── document/
│   ├── User.java                    # User MongoDB document
│   ├── Address.java                 # Embedded Address document
│   └── Product.java                 # Product MongoDB document
├── repository/
│   ├── UserRepository.java          # User MongoDB repository
│   └── ProductRepository.java       # Product MongoDB repository
└── service/
    ├── UserService.java             # User business logic
    └── ProductService.java          # Product business logic
```

## Features

- **Spring Data MongoDB** - JPA-like repository pattern for MongoDB
- **Automatic ID generation** - MongoDB ObjectId for document IDs
- **Nested documents** - Address embedded in User document
- **Array fields** - Hobbies and Tags as list fields
- **Custom queries** - Using `@Query` annotation with MongoDB query syntax
- **Bulk operations** - Insert multiple documents at once
- **Sample data loader** - Automatically loads sample data on startup

## Technologies

- Java 21
- Spring Boot 3.2.1
- Spring Data MongoDB
- Lombok
- Maven

