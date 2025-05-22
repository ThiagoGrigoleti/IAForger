package com.iaforge.IAForger.DTO;


import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public class UserResponseDTO<T> {
    private String status;
    private int code;
    private String message;
    private T data;
    private LocalDateTime timestamp;


    public static <T> UserResponseDTO<T> success(T data, String message) {
        return UserResponseDTO.<T>builder()
                .status("success")
                .code(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static UserResponseDTO<Object> error(String message, @NotNull HttpStatus status) {
        return UserResponseDTO.builder()
                .status("error")
                .code(status.value())
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}