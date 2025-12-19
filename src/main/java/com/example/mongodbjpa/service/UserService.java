package com.example.mongodbjpa.service;

import com.example.mongodbjpa.document.User;
import com.example.mongodbjpa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    /**
     * Insert a single user
     */
    public User insertUser(User user) {
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        log.info("User inserted with ID: {}", savedUser.getId());
        return savedUser;
    }

    /**
     * Insert multiple users at once (bulk insert)
     */
    public List<User> insertUsers(List<User> users) {
        LocalDateTime now = LocalDateTime.now();
        users.forEach(user -> {
            user.setCreatedAt(now);
            user.setUpdatedAt(now);
        });
        List<User> savedUsers = userRepository.saveAll(users);
        log.info("Inserted {} users", savedUsers.size());
        return savedUsers;
    }

    /**
     * Insert user only if email doesn't exist
     */
    public User insertUserIfNotExists(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            log.warn("User with email {} already exists", user.getEmail());
            throw new RuntimeException("User with email already exists: " + user.getEmail());
        }
        return insertUser(user);
    }

    /**
     * Find user by ID
     */
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    /**
     * Find user by email
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Find all users
     */
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Find users by first name
     */
    public List<User> findByFirstName(String firstName) {
        return userRepository.findByFirstName(firstName);
    }

    /**
     * Find users by city
     */
    public List<User> findByCity(String city) {
        return userRepository.findByAddressCity(city);
    }

    /**
     * Find users by age range
     */
    public List<User> findByAgeRange(Integer minAge, Integer maxAge) {
        return userRepository.findByAgeBetween(minAge, maxAge);
    }

    /**
     * Update user
     */
    public User updateUser(String id, User updatedUser) {
        return userRepository.findById(id)
                .map(existingUser -> {
                    existingUser.setFirstName(updatedUser.getFirstName());
                    existingUser.setLastName(updatedUser.getLastName());
                    existingUser.setEmail(updatedUser.getEmail());
                    existingUser.setAge(updatedUser.getAge());
                    existingUser.setAddress(updatedUser.getAddress());
                    existingUser.setHobbies(updatedUser.getHobbies());
                    existingUser.setUpdatedAt(LocalDateTime.now());
                    return userRepository.save(existingUser);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    /**
     * Delete user by ID
     */
    public void deleteUser(String id) {
        userRepository.deleteById(id);
        log.info("Deleted user with ID: {}", id);
    }

    /**
     * Delete all users
     */
    public void deleteAllUsers() {
        userRepository.deleteAll();
        log.info("Deleted all users");
    }

    /**
     * Count total users
     */
    public long countUsers() {
        return userRepository.count();
    }
}

