package com.example.mongodbjpa.repository;

import com.example.mongodbjpa.document.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    // Find by email
    Optional<User> findByEmail(String email);

    // Find all users by first name
    List<User> findByFirstName(String firstName);

    // Find all users by last name
    List<User> findByLastName(String lastName);

    // Find users by age greater than
    List<User> findByAgeGreaterThan(Integer age);

    // Find users by age between
    List<User> findByAgeBetween(Integer minAge, Integer maxAge);

    // Find users by city (nested field)
    List<User> findByAddressCity(String city);

    // Custom query - find by first name containing (case-insensitive)
    @Query("{ 'first_name': { $regex: ?0, $options: 'i' } }")
    List<User> findByFirstNameContainingIgnoreCase(String firstName);

    // Check if email exists
    boolean existsByEmail(String email);
}

