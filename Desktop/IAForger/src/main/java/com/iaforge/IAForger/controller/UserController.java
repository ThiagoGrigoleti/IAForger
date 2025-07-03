package com.iaforge.IAForger.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.iaforge.IAForger.service.UserService;
import com.iaforge.IAForger.DTO.UserRequestDTO;
import com.iaforge.IAForger.DTO.UserResponseDTO;
import com.iaforge.IAForger.exception.UserNotFoundException;
import com.iaforge.IAForger.exception.UserAlreadyExistsException;

import jakarta.validation.Valid;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.lang.management.ManagementFactory;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        Optional<UserResponseDTO> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponseDTO> getUserByUsername(@PathVariable String username) {
        Optional<UserResponseDTO> user = userService.getUserByUsername(username);
        return user.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        try {
            UserResponseDTO createdUser = userService.createUser(userRequestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDTO userRequestDTO) {
        try {
            UserResponseDTO updatedUser = userService.updateUser(id, userRequestDTO);
            return ResponseEntity.ok(updatedUser);
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("IAForger API is running!");
    }
    
    // ========== UTILITY FUNCTIONS =========
    
    /**
     * Get system information and application status
     */
    @GetMapping("/system-info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        
        // Application info
        systemInfo.put("applicationName", "IAForger");
        systemInfo.put("version", "1.0.0");
        systemInfo.put("framework", "Spring Boot 3.4.5");
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        
        // System info
        Runtime runtime = Runtime.getRuntime();
        systemInfo.put("totalMemory", runtime.totalMemory() / (1024 * 1024) + " MB");
        systemInfo.put("freeMemory", runtime.freeMemory() / (1024 * 1024) + " MB");
        systemInfo.put("maxMemory", runtime.maxMemory() / (1024 * 1024) + " MB");
        systemInfo.put("availableProcessors", runtime.availableProcessors());
        
        // Time info
        systemInfo.put("currentTime", LocalDateTime.now().toString());
        systemInfo.put("timezone", ZoneId.systemDefault().toString());
        systemInfo.put("uptime", ManagementFactory.getRuntimeMXBean().getUptime() + " ms");
        
        return ResponseEntity.ok(systemInfo);
    }
    
    /**
     * Validate password strength without storing it
     */
    @PostMapping("/validate-password")
    public ResponseEntity<Map<String, Object>> validatePassword(@RequestBody Map<String, String> request) {
        String password = request.get("password");
        
        if (password == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Password is required"));
        }
        
        Map<String, Object> validation = new HashMap<>();
        List<String> suggestions = new ArrayList<>();
        int score = 0;
        
        // Length check
        if (password.length() >= 8) {
            score += 2;
        } else {
            suggestions.add("Use at least 8 characters");
        }
        
        // Uppercase check
        if (password.matches(".*[A-Z].*")) {
            score += 1;
        } else {
            suggestions.add("Include uppercase letters");
        }
        
        // Lowercase check
        if (password.matches(".*[a-z].*")) {
            score += 1;
        } else {
            suggestions.add("Include lowercase letters");
        }
        
        // Number check
        if (password.matches(".*\\d.*")) {
            score += 1;
        } else {
            suggestions.add("Include numbers");
        }
        
        // Special character check
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>?].*")) {
            score += 2;
        } else {
            suggestions.add("Include special characters (!@#$%^&*)");
        }
        
        // Common password check
        List<String> commonPasswords = Arrays.asList("password", "123456", "admin", "qwerty", "letmein");
        if (commonPasswords.contains(password.toLowerCase())) {
            score = Math.max(0, score - 3);
            suggestions.add("Avoid common passwords");
        }
        
        // Determine strength
        String strength;
        if (score >= 6) {
            strength = "Strong";
        } else if (score >= 4) {
            strength = "Medium";
        } else {
            strength = "Weak";
        }
        
        validation.put("score", score);
        validation.put("maxScore", 7);
        validation.put("strength", strength);
        validation.put("suggestions", suggestions);
        validation.put("isValid", score >= 4);
        
        return ResponseEntity.ok(validation);
    }
    
    /**
     * Generate random data for testing purposes
     */
    @GetMapping("/generate-test-data")
    public ResponseEntity<Map<String, Object>> generateTestData(@RequestParam(defaultValue = "user") String type) {
        Map<String, Object> testData = new HashMap<>();
        Random random = new Random();
        
        switch (type.toLowerCase()) {
            case "user":
                String[] firstNames = {"John", "Jane", "Alex", "Sarah", "Mike", "Emma", "David", "Lisa", "Chris", "Anna"};
                String[] lastNames = {"Smith", "Johnson", "Brown", "Davis", "Miller", "Wilson", "Moore", "Taylor", "Anderson", "Thomas"};
                String[] domains = {"example.com", "test.org", "demo.net", "sample.io", "mock.dev"};
                
                String firstName = firstNames[random.nextInt(firstNames.length)];
                String lastName = lastNames[random.nextInt(lastNames.length)];
                String username = (firstName + lastName + random.nextInt(1000)).toLowerCase();
                String email = username + "@" + domains[random.nextInt(domains.length)];
                
                testData.put("username", username);
                testData.put("email", email);
                testData.put("firstName", firstName);
                testData.put("lastName", lastName);
                testData.put("role", random.nextBoolean() ? "USER" : "ADMIN");
                testData.put("password", "TempPass" + random.nextInt(10000));
                break;
                
            case "product":
                String[] productNames = {"Laptop", "Smartphone", "Tablet", "Headphones", "Camera", "Monitor", "Keyboard", "Mouse"};
                String[] categories = {"Electronics", "Computers", "Audio", "Mobile", "Accessories"};
                
                testData.put("name", productNames[random.nextInt(productNames.length)] + " " + (random.nextInt(9) + 1));
                testData.put("category", categories[random.nextInt(categories.length)]);
                testData.put("price", Math.round((random.nextDouble() * 1000 + 50) * 100.0) / 100.0);
                testData.put("description", "High-quality " + productNames[random.nextInt(productNames.length)].toLowerCase() + " with advanced features");
                break;
                
            case "api-key":
                String apiKey = "IAF_" + Long.toHexString(random.nextLong()).toUpperCase() + 
                               Long.toHexString(random.nextLong()).toUpperCase();
                testData.put("apiKey", apiKey);
                testData.put("type", "development");
                testData.put("expiresIn", "30 days");
                break;
                
            default:
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid type. Supported: user, product, api-key"));
        }
        
        testData.put("generatedAt", LocalDateTime.now().toString());
        testData.put("type", type);
        
        return ResponseEntity.ok(testData);
    }
}
