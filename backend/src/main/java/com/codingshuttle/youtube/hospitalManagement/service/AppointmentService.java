package com.codingshuttle.youtube.hospitalManagement.service;

import com.codingshuttle.youtube.hospitalManagement.dto.AppointmentResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.CreateAppointmentRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.Mapper;
import com.codingshuttle.youtube.hospitalManagement.dto.RescheduleRequestDto;
import com.codingshuttle.youtube.hospitalManagement.entity.Appointment;
import com.codingshuttle.youtube.hospitalManagement.entity.Doctor;
import com.codingshuttle.youtube.hospitalManagement.entity.Patient;
import com.codingshuttle.youtube.hospitalManagement.entity.type.AppointmentStatus;
import com.codingshuttle.youtube.hospitalManagement.repository.AppointmentRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.DoctorRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Transactional
    public AppointmentResponseDto createNewAppointment(Long patientId, CreateAppointmentRequestDto req) {
        if (!req.getAppointmentTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment time must be in the future");
        }
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found"));
        Doctor doctor = doctorRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        if (appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), req.getAppointmentTime(), AppointmentStatus.BOOKED)) {
            throw new IllegalStateException("Doctor is already booked at that time, pick another slot");
        }
        Appointment appointment = Appointment.builder()
                .reason(req.getReason())
                .appointmentTime(req.getAppointmentTime())
                .patient(patient)
                .doctor(doctor)
                .build();
        return Mapper.appointment(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsOfPatient(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patientId)
                .stream().map(Mapper::appointment).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAllAppointmentsOfDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByAppointmentTimeAsc(doctorId)
                .stream().map(Mapper::appointment).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAllAppointments() {
        return appointmentRepository.findAllByOrderByAppointmentTimeDesc()
                .stream().map(Mapper::appointment).toList();
    }

    @Transactional
    public AppointmentResponseDto cancelAppointment(Long appointmentId, Long patientId) {
        Appointment a = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));
        if (!a.getPatient().getId().equals(patientId)) throw new AccessDeniedException("Not your appointment");
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be cancelled");
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        return Mapper.appointment(a);
    }

    @Transactional
    public AppointmentResponseDto completeAppointment(Long appointmentId, Long doctorId) {
        Appointment a = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));
        if (!a.getDoctor().getId().equals(doctorId)) throw new AccessDeniedException("Not your appointment");
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be completed");
        }
        a.setStatus(AppointmentStatus.COMPLETED);
        return Mapper.appointment(a);
    }

    @Transactional
    public AppointmentResponseDto rescheduleAppointment(Long appointmentId, Long patientId, RescheduleRequestDto req) {
        Appointment a = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));
        if (!a.getPatient().getId().equals(patientId)) throw new AccessDeniedException("Not your appointment");
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be rescheduled");
        }
        if (!req.getAppointmentTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment time must be in the future");
        }
        Doctor doctor = req.getDoctorId() == null ? a.getDoctor()
                : doctorRepository.findById(req.getDoctorId())
                        .orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        moveTo(a, doctor, req.getAppointmentTime());
        return Mapper.appointment(a);
    }

    @Transactional
    public AppointmentResponseDto reassignAppointment(Long appointmentId, Long doctorId) {
        Appointment a = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be reassigned");
        }
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        moveTo(a, doctor, a.getAppointmentTime());
        return Mapper.appointment(a);
    }

    private void moveTo(Appointment a, Doctor doctor, LocalDateTime time) {
        boolean sameSlot = doctor.getId().equals(a.getDoctor().getId()) && time.equals(a.getAppointmentTime());
        if (!sameSlot && appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), time, AppointmentStatus.BOOKED)) {
            throw new IllegalStateException("Doctor is already booked at that time, pick another slot");
        }
        a.setDoctor(doctor);
        a.setAppointmentTime(time);
    }
}
