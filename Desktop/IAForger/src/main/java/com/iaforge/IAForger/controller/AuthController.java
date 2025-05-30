package com.iaforge.IAForger.controller;

import com.iaforge.IAForger.DTO.LoginRequest;
import com.iaforge.IAForger.DTO.LoginResponse;
import com.iaforge.IAForger.DTO.User.UserRequestDTO;
import com.iaforge.IAForger.exceptions.EmailAlreadyExistsException;
import com.iaforge.IAForger.security.JwtUtils;
import com.iaforge.IAForger.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final JwtUtils jwtUtils;

    public AuthController(
            AuthenticationManager authenticationManager,
            AuthService authService,
            JwtUtils jwtUtils
    ) {
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.jwtUtils = jwtUtils;
    }

    // Login de usuário
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request) {
        try {
            // Autentica o usuário
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Gera token JWT
            String jwtToken = jwtUtils.generateToken(authentication);

            return ResponseEntity.ok(
                    LoginResponse.success("Login realizado com sucesso", jwtToken)
            );

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(LoginResponse.error("Credenciais inválidas"));
        }
    }

    // Registro de novo usuário
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> registerUser(@Valid @RequestBody UserRequestDTO request) {
        try {
            authService.registerUser(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(LoginResponse.success("Usuário registrado com sucesso", null));

        } catch (EmailAlreadyExistsException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(LoginResponse.error(ex.getMessage()));
        }
    }

    // Refresh token
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@RequestHeader("Authorization") String oldToken) {
        try {
            if (oldToken != null && oldToken.startsWith("Bearer ")) {
                String jwt = oldToken.substring(7);

                if (jwtUtils.validateToken(jwt)) {
                    String username = jwtUtils.getUsernameFromToken(jwt);
                    String newToken = jwtUtils.generateToken(username);

                    return ResponseEntity.ok(
                            LoginResponse.success("Token atualizado", newToken)
                    );
                }
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(LoginResponse.error("Token inválido ou expirado"));

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(LoginResponse.error("Erro ao atualizar token"));
        }
    }
}