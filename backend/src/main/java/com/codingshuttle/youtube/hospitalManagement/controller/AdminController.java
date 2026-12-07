package com.codingshuttle.youtube.hospitalManagement.controller;

import com.codingshuttle.youtube.hospitalManagement.dto.*;
import com.codingshuttle.youtube.hospitalManagement.service.AdminService;
import com.codingshuttle.youtube.hospitalManagement.service.AppointmentService;
import com.codingshuttle.youtube.hospitalManagement.service.DepartmentService;
import com.codingshuttle.youtube.hospitalManagement.service.DoctorService;
import com.codingshuttle.youtube.hospitalManagement.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final AdminService adminService;
    private final DepartmentService departmentService;

    @GetMapping("/stats")
    public ResponseEntity<StatsResponseDto> stats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    @GetMapping("/patients")
    public ResponseEntity<List<PatientResponseDto>> getAllPatients(
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return ResponseEntity.ok(patientService.getAllPatients(page, size));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponseDto>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @PostMapping("/doctors")
    public ResponseEntity<DoctorResponseDto> createDoctor(@Valid @RequestBody CreateDoctorRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createDoctor(req));
    }

    @PutMapping("/appointments/{id}/reassign/{doctorId}")
    public ResponseEntity<AppointmentResponseDto> reassign(@PathVariable Long id, @PathVariable Long doctorId) {
        return ResponseEntity.ok(appointmentService.reassignAppointment(id, doctorId));
    }

    @PostMapping("/departments")
    public ResponseEntity<DepartmentResponseDto> createDepartment(@Valid @RequestBody CreateDepartmentRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentService.create(req.getName()));
    }

    @PostMapping("/departments/{id}/doctors/{doctorId}")
    public ResponseEntity<DepartmentResponseDto> addDoctorToDepartment(@PathVariable Long id, @PathVariable Long doctorId) {
        return ResponseEntity.ok(departmentService.addDoctor(id, doctorId));
    }

    @DeleteMapping("/departments/{id}/doctors/{doctorId}")
    public ResponseEntity<DepartmentResponseDto> removeDoctorFromDepartment(@PathVariable Long id, @PathVariable Long doctorId) {
        return ResponseEntity.ok(departmentService.removeDoctor(id, doctorId));
    }

    @PutMapping("/departments/{id}/head/{doctorId}")
    public ResponseEntity<DepartmentResponseDto> setDepartmentHead(@PathVariable Long id, @PathVariable Long doctorId) {
        return ResponseEntity.ok(departmentService.setHead(id, doctorId));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
