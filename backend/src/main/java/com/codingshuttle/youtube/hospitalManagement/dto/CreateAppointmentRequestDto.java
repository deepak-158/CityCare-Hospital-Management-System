package com.codingshuttle.youtube.hospitalManagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateAppointmentRequestDto {
    @NotNull(message = "Doctor is required")
    private Long doctorId;
    @NotNull(message = "Appointment time is required")
    private LocalDateTime appointmentTime;
    @Size(max = 500, message = "Reason must be at most 500 characters")
    private String reason;
}
