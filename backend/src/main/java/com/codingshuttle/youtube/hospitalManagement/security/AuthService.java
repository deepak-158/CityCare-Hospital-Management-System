package com.codingshuttle.youtube.hospitalManagement.security;

import com.codingshuttle.youtube.hospitalManagement.dto.*;
import com.codingshuttle.youtube.hospitalManagement.entity.Patient;
import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.entity.type.RoleType;
import com.codingshuttle.youtube.hospitalManagement.repository.PatientRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PatientRepository patientRepository;

    public LoginResponseDto login(LoginRequestDto req) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername().trim().toLowerCase(), req.getPassword()));
        User user = (User) authentication.getPrincipal();
        return new LoginResponseDto(authUtil.generateAccessToken(user), user.getId(), user.getUsername(), user.getRoles());
    }

    // Public signup always creates a PATIENT. Doctors are created by an admin.
    @Transactional
    public SignupResponseDto signup(SignUpRequestDto req) {
        String email = req.getUsername().trim().toLowerCase();
        if (userRepository.findByUsername(email).isPresent()) {
            throw new IllegalStateException("An account with this email already exists");
        }
        User user = userRepository.save(User.builder()
                .username(email)
                .password(passwordEncoder.encode(req.getPassword()))
                .roles(new HashSet<>(Set.of(RoleType.PATIENT)))
                .build());
        patientRepository.save(Patient.builder()
                .name(req.getName().trim())
                .email(email)
                .user(user)
                .appointments(new ArrayList<>())
                .build());
        return new SignupResponseDto(user.getId(), user.getUsername());
    }
}
