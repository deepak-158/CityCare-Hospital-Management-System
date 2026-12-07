package com.codingshuttle.youtube.hospitalManagement.config;

import com.codingshuttle.youtube.hospitalManagement.dto.CreateDoctorRequestDto;
import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.entity.type.RoleType;
import com.codingshuttle.youtube.hospitalManagement.repository.DoctorRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.UserRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.DepartmentRepository;
import com.codingshuttle.youtube.hospitalManagement.service.DepartmentService;
import com.codingshuttle.youtube.hospitalManagement.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

// Creates the first admin and a few demo doctors on an empty database.
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final DepartmentRepository departmentRepository;
    private final DepartmentService departmentService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername(adminEmail.toLowerCase()).isEmpty()) {
            userRepository.save(User.builder()
                    .username(adminEmail.toLowerCase())
                    .password(passwordEncoder.encode(adminPassword))
                    .roles(new HashSet<>(Set.of(RoleType.ADMIN)))
                    .build());
        }
        if (doctorRepository.count() == 0) {
            add("Dr. Rakesh Mehta", "rakesh.mehta@hospital.com", "Cardiology");
            add("Dr. Sneha Kapoor", "sneha.kapoor@hospital.com", "Dermatology");
            add("Dr. Arjun Nair", "arjun.nair@hospital.com", "Orthopedics");
        }
        if (departmentRepository.count() == 0) {
            var doctors = doctorRepository.findAll();
            for (var doc : doctors) {
                var dept = departmentService.create(doc.getSpecialization());
                departmentService.addDoctor(dept.getId(), doc.getId());
                departmentService.setHead(dept.getId(), doc.getId());
            }
        }
    }

    private void add(String name, String email, String specialization) {
        CreateDoctorRequestDto d = new CreateDoctorRequestDto();
        d.setName(name);
        d.setEmail(email);
        d.setPassword("Doctor@123");
        d.setSpecialization(specialization);
        doctorService.createDoctor(d);
    }
}
