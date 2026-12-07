package com.codingshuttle.youtube.hospitalManagement.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SignUpRequestDto {
    @NotBlank(message = "Name is required")
    @Size(max = 40, message = "Name must be at most 40 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}
