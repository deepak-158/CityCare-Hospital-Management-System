package com.codingshuttle.youtube.hospitalManagement;

import com.codingshuttle.youtube.hospitalManagement.dto.AppointmentResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.CreateAppointmentRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.RescheduleRequestDto;
import com.codingshuttle.youtube.hospitalManagement.entity.Appointment;
import com.codingshuttle.youtube.hospitalManagement.entity.Doctor;
import com.codingshuttle.youtube.hospitalManagement.entity.Patient;
import com.codingshuttle.youtube.hospitalManagement.repository.AppointmentRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.DoctorRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.PatientRepository;
import com.codingshuttle.youtube.hospitalManagement.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock AppointmentRepository appointmentRepository;
    @Mock DoctorRepository doctorRepository;
    @Mock PatientRepository patientRepository;
    @InjectMocks AppointmentService service;

    private CreateAppointmentRequestDto request(LocalDateTime time) {
        CreateAppointmentRequestDto r = new CreateAppointmentRequestDto();
        r.setDoctorId(2L);
        r.setAppointmentTime(time);
        r.setReason("Checkup");
        return r;
    }

    @Test
    void rejectsPastTime() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createNewAppointment(1L, request(LocalDateTime.now().minusDays(1))));
    }

    @Test
    void rejectsDoubleBooking() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(Patient.builder().id(1L).name("A").build()));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(Doctor.builder().id(2L).name("D").build()));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any())).thenReturn(true);
        assertThrows(IllegalStateException.class,
                () -> service.createNewAppointment(1L, request(LocalDateTime.now().plusDays(1))));
    }

    @Test
    void booksAppointment() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(Patient.builder().id(1L).name("A").build()));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(Doctor.builder().id(2L).name("D").build()));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any())).thenReturn(false);
        when(appointmentRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        AppointmentResponseDto dto = service.createNewAppointment(1L, request(LocalDateTime.now().plusDays(1)));
        assertEquals("BOOKED", dto.getStatus());
        assertEquals("D", dto.getDoctor().getName());
    }

    private Appointment existing(LocalDateTime time) {
        return Appointment.builder().id(5L)
                .patient(Patient.builder().id(1L).name("A").build())
                .doctor(Doctor.builder().id(2L).name("D").build())
                .appointmentTime(time).build();
    }

    private RescheduleRequestDto reschedule(LocalDateTime time) {
        RescheduleRequestDto r = new RescheduleRequestDto();
        r.setAppointmentTime(time);
        return r;
    }

    @Test
    void reschedulesToNewTime() {
        LocalDateTime newTime = LocalDateTime.now().plusDays(3);
        Appointment a = existing(LocalDateTime.now().plusDays(1));
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(a));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any())).thenReturn(false);
        AppointmentResponseDto dto = service.rescheduleAppointment(5L, 1L, reschedule(newTime));
        assertEquals(newTime, dto.getAppointmentTime());
    }

    @Test
    void rescheduleRejectsTakenSlot() {
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(existing(LocalDateTime.now().plusDays(1))));
        when(appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any())).thenReturn(true);
        assertThrows(IllegalStateException.class,
                () -> service.rescheduleAppointment(5L, 1L, reschedule(LocalDateTime.now().plusDays(3))));
    }

    @Test
    void rescheduleRejectsOtherPatient() {
        when(appointmentRepository.findById(5L)).thenReturn(Optional.of(existing(LocalDateTime.now().plusDays(1))));
        assertThrows(AccessDeniedException.class,
                () -> service.rescheduleAppointment(5L, 99L, reschedule(LocalDateTime.now().plusDays(3))));
    }
}
