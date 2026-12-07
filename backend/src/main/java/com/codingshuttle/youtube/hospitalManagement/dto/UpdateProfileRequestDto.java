package com.codingshuttle.youtube.hospitalManagement.dto;

import com.codingshuttle.youtube.hospitalManagement.entity.type.BloodGroupType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequestDto {
    @NotBlank(message = "Name is required")
    @Size(max = 40, message = "Name must be at most 40 characters")
    private String name;
    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;
    private String gender;
    private BloodGroupType bloodGroup;
}
