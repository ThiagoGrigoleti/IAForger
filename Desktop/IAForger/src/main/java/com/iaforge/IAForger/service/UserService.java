package com.iaforge.IAForger.service;

import com.iaforge.IAForger.DTO.*;
import com.iaforge.IAForger.DTO.User.UserRequestDTO;
import com.iaforge.IAForger.DTO.User.UserResponseDTO;
import com.iaforge.IAForger.exception.EmailAlreadyExistsException;
import com.iaforge.IAForger.exception.*
import com.iaforge.IAForger.exception.InvalidRoleException;
import com.iaforge.IAForger.exception.UsernameAlreadyExistsException;
import com.iaforge.IAForger.exception.*;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.model.UserRole;
import com.iaforge.IAForger.repository.UserRepository;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDTO createUser(@NotNull UserRequestDTO requestDTO) {
        // Validação de email único
        if (userRepository.existsByEmail(requestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email já cadastrado");
        }

        // Validação de username único
        if (userRepository.existsByUsername(requestDTO.getUsername())) {
            throw new UsernameAlreadyExistsException("Username já está em uso");
        }

        User user = new User();
        user.setUsername(requestDTO.getUsername());
        user.setEmail(requestDTO.getEmail());
        user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        user.setBalance(requestDTO.getInitialBalance() != null ? requestDTO.getInitialBalance() : 0.0);

        // Processar roles
        Set<UserRole> roles = requestDTO.getRoles().stream()
                .map(role -> {
                    try {
                        return UserRole.valueOf(role.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        throw new InvalidRoleException("Role inválida: " + role);
                    }
                })
                .collect(Collectors.toSet());

        if (roles.isEmpty()) {
            roles.add(UserRole.CUSTOMER);
        }

        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
    }

    @Transactional
    public void updateBalance(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        if (user.getBalance() + amount < 0) {
            throw new InsufficientBalanceException("Saldo insuficiente");
        }

        userRepository.addToBalance(userId, amount);
    }

    public UserResponseDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        return mapToDTO(user);
    }

    @Contract("_ -> new")
    private @NotNull UserResponseDTO mapToDTO(@NotNull User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getBalance(),
                user.getRoles().stream()
                        .map(Enum::name)
                        .collect(Collectors.toSet()),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.isEnabled()
        );
    }
}