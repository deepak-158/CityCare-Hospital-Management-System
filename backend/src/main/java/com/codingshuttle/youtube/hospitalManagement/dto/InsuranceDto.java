package com.codingshuttle.youtube.hospitalManagement.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsuranceDto {
    @NotBlank(message = "Policy number is required")
    private String policyNumber;
    @NotBlank(message = "Provider is required")
    private String provider;
    @NotNull(message = "Valid-until date is required")
    @Future(message = "Valid-until date must be in the future")
    private LocalDate validUntil;
}
