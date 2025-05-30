package com.iaforge.IAForger.controller;

import com.iaforge.IAForger.DTO.User.UserResponseDTO;
import com.iaforge.IAForger.DTO.User.UserRequestDTO;
import com.iaforge.IAForger.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO requestDTO) {
        UserResponseDTO response = userService.createUser(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PatchMapping("/{userId}/balance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateBalance(
            @PathVariable Long userId,
            @RequestParam Double amount) {
        userService.updateBalance(userId, amount);
        return ResponseEntity.noContent().build();
    }
}