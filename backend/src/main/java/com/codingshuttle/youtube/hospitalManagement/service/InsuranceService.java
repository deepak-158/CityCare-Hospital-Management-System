package com.codingshuttle.youtube.hospitalManagement.service;

import com.codingshuttle.youtube.hospitalManagement.dto.InsuranceDto;
import com.codingshuttle.youtube.hospitalManagement.dto.Mapper;
import com.codingshuttle.youtube.hospitalManagement.dto.PatientResponseDto;
import com.codingshuttle.youtube.hospitalManagement.entity.Insurance;
import com.codingshuttle.youtube.hospitalManagement.entity.Patient;
import com.codingshuttle.youtube.hospitalManagement.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsuranceService {

    private final PatientRepository patientRepository;

    @Transactional
    public PatientResponseDto assignInsuranceToPatient(InsuranceDto dto, Long patientId) {
        Patient patient = find(patientId);
        Insurance insurance = Insurance.builder()
                .policyNumber(dto.getPolicyNumber().trim())
                .provider(dto.getProvider().trim())
                .validUntil(dto.getValidUntil())
                .build();
        insurance.setPatient(patient);
        patient.setInsurance(insurance);
        patientRepository.flush();
        return Mapper.patient(patient);
    }

    @Transactional
    public PatientResponseDto removeInsuranceFromPatient(Long patientId) {
        Patient patient = find(patientId);
        patient.setInsurance(null);
        return Mapper.patient(patient);
    }

    private Patient find(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + id));
    }
}
