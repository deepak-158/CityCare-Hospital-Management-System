package com.codingshuttle.youtube.hospitalManagement.controller;

import com.codingshuttle.youtube.hospitalManagement.dto.*;
import com.codingshuttle.youtube.hospitalManagement.security.AuthUtil;
import com.codingshuttle.youtube.hospitalManagement.service.AppointmentService;
import com.codingshuttle.youtube.hospitalManagement.service.InsuranceService;
import com.codingshuttle.youtube.hospitalManagement.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final InsuranceService insuranceService;

    @GetMapping("/profile")
    public ResponseEntity<PatientResponseDto> getProfile() {
        return ResponseEntity.ok(patientService.getPatientById(AuthUtil.currentUserId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<PatientResponseDto> updateProfile(@Valid @RequestBody UpdateProfileRequestDto req) {
        return ResponseEntity.ok(patientService.updateProfile(AuthUtil.currentUserId(), req));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponseDto>> myAppointments() {
        return ResponseEntity.ok(appointmentService.getAppointmentsOfPatient(AuthUtil.currentUserId()));
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponseDto> book(@Valid @RequestBody CreateAppointmentRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.createNewAppointment(AuthUtil.currentUserId(), req));
    }

    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<AppointmentResponseDto> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.cancelAppointment(id, AuthUtil.currentUserId()));
    }

    @PutMapping("/appointments/{id}/reschedule")
    public ResponseEntity<AppointmentResponseDto> reschedule(@PathVariable Long id,
                                                             @Valid @RequestBody RescheduleRequestDto req) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(id, AuthUtil.currentUserId(), req));
    }

    @PutMapping("/insurance")
    public ResponseEntity<PatientResponseDto> setInsurance(@Valid @RequestBody InsuranceDto req) {
        return ResponseEntity.ok(insuranceService.assignInsuranceToPatient(req, AuthUtil.currentUserId()));
    }

    @DeleteMapping("/insurance")
    public ResponseEntity<PatientResponseDto> removeInsurance() {
        return ResponseEntity.ok(insuranceService.removeInsuranceFromPatient(AuthUtil.currentUserId()));
    }
}
