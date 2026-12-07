package com.codingshuttle.youtube.hospitalManagement.service;

import com.codingshuttle.youtube.hospitalManagement.dto.CreateDoctorRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.DoctorResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.Mapper;
import com.codingshuttle.youtube.hospitalManagement.entity.Doctor;
import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.entity.type.RoleType;
import com.codingshuttle.youtube.hospitalManagement.repository.DoctorRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<DoctorResponseDto> getAllDoctors() {
        return doctorRepository.findAll().stream().map(Mapper::doctor).toList();
    }

    @Transactional
    public DoctorResponseDto createDoctor(CreateDoctorRequestDto req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.findByUsername(email).isPresent()) {
            throw new IllegalStateException("A user with this email already exists");
        }
        User user = userRepository.save(User.builder()
                .username(email)
                .password(passwordEncoder.encode(req.getPassword()))
                .roles(new HashSet<>(Set.of(RoleType.DOCTOR)))
                .build());
        Doctor doctor = Doctor.builder()
                .name(req.getName().trim())
                .specialization(req.getSpecialization().trim())
                .email(email)
                .user(user)
                .build();
        return Mapper.doctor(doctorRepository.save(doctor));
    }
}
