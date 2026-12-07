package com.codingshuttle.youtube.hospitalManagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RescheduleRequestDto {
    @NotNull(message = "New appointment time is required")
    private LocalDateTime appointmentTime;
    // optional: move the appointment to another doctor
    private Long doctorId;
}
