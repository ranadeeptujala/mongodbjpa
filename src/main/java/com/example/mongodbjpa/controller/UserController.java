package com.example.mongodbjpa.controller;

import com.example.mongodbjpa.document.User;
import com.example.mongodbjpa.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * INSERT - Create a single user
     * POST /api/users
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    /**
     * INSERT - Create multiple users (bulk insert)
     * POST /api/users/bulk
     */
    @PostMapping("/bulk")
    public ResponseEntity<List<User>> createUsers(@RequestBody List<User> users) {
        List<User> createdUsers = userService.insertUsers(users);
        return new ResponseEntity<>(createdUsers, HttpStatus.CREATED);
    }

    /**
     * INSERT - Create user if not exists
     * POST /api/users/unique
     */
    @PostMapping("/unique")
    public ResponseEntity<User> createUserIfNotExists(@RequestBody User user) {
        User createdUser = userService.insertUserIfNotExists(user);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    /**
     * READ - Get all users
     * GET /api/users
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

    /**
     * READ - Get user by ID
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * READ - Get user by email
     * GET /api/users/email/{email}
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        return userService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * READ - Get users by first name
     * GET /api/users/firstname/{firstName}
     */
    @GetMapping("/firstname/{firstName}")
    public ResponseEntity<List<User>> getUsersByFirstName(@PathVariable String firstName) {
        return ResponseEntity.ok(userService.findByFirstName(firstName));
    }

    /**
     * READ - Get users by city
     * GET /api/users/city/{city}
     */
    @GetMapping("/city/{city}")
    public ResponseEntity<List<User>> getUsersByCity(@PathVariable String city) {
        return ResponseEntity.ok(userService.findByCity(city));
    }

    /**
     * READ - Get users by age range
     * GET /api/users/age?min=18&max=30
     */
    @GetMapping("/age")
    public ResponseEntity<List<User>> getUsersByAgeRange(
            @RequestParam Integer min,
            @RequestParam Integer max) {
        return ResponseEntity.ok(userService.findByAgeRange(min, max));
    }

    /**
     * READ - Count total users
     * GET /api/users/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countUsers() {
        return ResponseEntity.ok(userService.countUsers());
    }

    /**
     * UPDATE - Update user by ID
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id, @RequestBody User user) {
        User updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * DELETE - Delete user by ID
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE - Delete all users
     * DELETE /api/users
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteAllUsers() {
        userService.deleteAllUsers();
        return ResponseEntity.noContent().build();
    }
}

