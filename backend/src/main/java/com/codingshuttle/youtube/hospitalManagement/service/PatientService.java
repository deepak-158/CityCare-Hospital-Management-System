package com.codingshuttle.youtube.hospitalManagement.service;

import com.codingshuttle.youtube.hospitalManagement.dto.Mapper;
import com.codingshuttle.youtube.hospitalManagement.dto.PatientResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.UpdateProfileRequestDto;
import com.codingshuttle.youtube.hospitalManagement.entity.Patient;
import com.codingshuttle.youtube.hospitalManagement.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public PatientResponseDto getPatientById(Long patientId) {
        return Mapper.patient(find(patientId));
    }

    @Transactional(readOnly = true)
    public List<PatientResponseDto> getAllPatients(int page, int size) {
        return patientRepository.findAllPatients(PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100)))
                .stream().map(Mapper::patient).toList();
    }

    @Transactional
    public PatientResponseDto updateProfile(Long patientId, UpdateProfileRequestDto req) {
        Patient p = find(patientId);
        p.setName(req.getName().trim());
        p.setBirthDate(req.getBirthDate());
        p.setGender(req.getGender());
        p.setBloodGroup(req.getBloodGroup());
        return Mapper.patient(p);
    }

    private Patient find(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + id));
    }
}
