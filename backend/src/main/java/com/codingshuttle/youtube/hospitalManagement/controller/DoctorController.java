package com.codingshuttle.youtube.hospitalManagement.controller;

import com.codingshuttle.youtube.hospitalManagement.dto.AppointmentResponseDto;
import com.codingshuttle.youtube.hospitalManagement.security.AuthUtil;
import com.codingshuttle.youtube.hospitalManagement.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final AppointmentService appointmentService;

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponseDto>> myAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointmentsOfDoctor(AuthUtil.currentUserId()));
    }

    @PutMapping("/appointments/{id}/complete")
    public ResponseEntity<AppointmentResponseDto> complete(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.completeAppointment(id, AuthUtil.currentUserId()));
    }
}
