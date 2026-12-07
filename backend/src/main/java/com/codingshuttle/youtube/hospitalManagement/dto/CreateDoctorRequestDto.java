package com.codingshuttle.youtube.hospitalManagement.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateDoctorRequestDto {
    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    @NotBlank(message = "Specialization is required")
    @Size(max = 100)
    private String specialization;
}
