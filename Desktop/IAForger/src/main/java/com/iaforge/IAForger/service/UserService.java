package com.iaforge.IAForger.service;

import com.iaforge.IAForger.DTO.UserRequestDTO;
import com.iaforge.IAForger.DTO.UserResponseDTO;
import com.iaforge.IAForger.exception.EmailAlreadyExistsException;
import com.iaforge.IAForger.exception.InvalidRoleException;
import com.iaforge.IAForger.exception.UsernameAlreadyExistsException;
import com.iaforge.IAForger.roles.UserRole;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.repository.UserRepository;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO registerUser(@NotNull UserRequestDTO userRequest) {
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new EmailAlreadyExistsException("Email já cadastrado");
        }

        if (userRepository.existsByUsername(userRequest.getUsername())) {
            throw new UsernameAlreadyExistsException("Username já está em uso");
        }

        User newUser = new User();
        newUser.setUsername(userRequest.getUsername());
        newUser.setEmail(userRequest.getEmail());
        newUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));

        // Definir roles
        Set<UserRole> roles = new HashSet<>();
        if(userRequest.getRole() != null) {
            try {
                roles.add(UserRole.valueOf(userRequest.getRole()));
            } catch (IllegalArgumentException ex) {
                throw new InvalidRoleException("Role inválida: " + userRequest.getRole());
            }
        } else {
            roles.add(UserRole.CUSTOMER); // Default
        }

        newUser.setRoles(roles);

        User savedUser = userRepository.save(newUser);
        return mapToDTO(savedUser);
    }

    public UserResponseDTO getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return mapToDTO(user);
    }

    @Contract("_ -> new")
    private @NotNull UserResponseDTO mapToDTO(@NotNull User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getBalance(),
                user.getRoles()
        );
    }
    public double addUserBalance(@NotNull User user, double amount){
        user.setBalance(user.getBalance() + amount);
        return user.getBalance();
    }
    public double subtractUserBalance(@NotNull User user, double amount){
         user.setBalance(user.getBalance() - amount);
         return user.getBalance();
    }



}