package com.iaforge.IAForger.controller;

import com.iaforge.IAForger.DTO.User.UserRequestDTO;
import com.iaforge.IAForger.DTO.User.UserResponseDTO;
import com.iaforge.IAForger.repository.UserRepository;
import com.iaforge.IAForger.service.UserService;
import jakarta.validation.Valid;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(
            @RequestBody @Valid UserRequestDTO userRequest) {

        UserResponseDTO response = userService.registerUser(userRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER', 'CUSTOMER')")
    public ResponseEntity<UserResponseDTO> getCurrentUser(
            @AuthenticationPrincipal @NotNull UserDetails userDetails) {

        UserResponseDTO response = userService.getUserProfile(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    // Admin endpoints
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return userRepository.findById(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        return userRepository.deleteById(id);
    }
    @GetMapping("/{id}"
    @PreAuthorize("hasRole('Owner')")
    public ResponseEntity<UserResponseDTO>getUserByEmail(@PathVariable String email){
        return userRepository.findByEmail(email);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")

}