package com.iaforge.IAForger.service;

import com.iaforge.IAForger.DTO.User.UserRequestDTO;
import com.iaforge.IAForger.exceptions.EmailAlreadyExistsException;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.repository.UserRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.management.openmbean.KeyAlreadyExistsException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerUser(@NotNull UserRequestDTO request) throws KeyAlreadyExistsException {
        if (userRepository.exists(request.getUserID())) {
            throw new KeyAlreadyExistsException("Email já cadastrado");
        }

        User newUser = new User();
        newUser.setId(request.getUserID());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setFullName(request.getFullName());

        userRepository.save(newUser);
    }
}