package com.codingshuttle.youtube.hospitalManagement.service;

import com.codingshuttle.youtube.hospitalManagement.dto.DepartmentResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.Mapper;
import com.codingshuttle.youtube.hospitalManagement.entity.Department;
import com.codingshuttle.youtube.hospitalManagement.entity.Doctor;
import com.codingshuttle.youtube.hospitalManagement.repository.DepartmentRepository;
import com.codingshuttle.youtube.hospitalManagement.repository.DoctorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public List<DepartmentResponseDto> getAll() {
        return departmentRepository.findAll().stream().map(Mapper::department).toList();
    }

    @Transactional
    public DepartmentResponseDto create(String name) {
        String clean = name.trim();
        if (departmentRepository.existsByNameIgnoreCase(clean)) {
            throw new IllegalStateException("A department with this name already exists");
        }
        Department d = new Department();
        d.setName(clean);
        return Mapper.department(departmentRepository.save(d));
    }

    @Transactional
    public DepartmentResponseDto addDoctor(Long departmentId, Long doctorId) {
        Department d = findDepartment(departmentId);
        Doctor doctor = findDoctor(doctorId);
        if (d.getDoctors().stream().anyMatch(x -> x.getId().equals(doctorId))) {
            throw new IllegalStateException("Doctor is already in this department");
        }
        d.getDoctors().add(doctor);
        return Mapper.department(d);
    }

    @Transactional
    public DepartmentResponseDto removeDoctor(Long departmentId, Long doctorId) {
        Department d = findDepartment(departmentId);
        d.getDoctors().removeIf(x -> x.getId().equals(doctorId));
        if (d.getHeadDoctor() != null && d.getHeadDoctor().getId().equals(doctorId)) {
            d.setHeadDoctor(null);
        }
        return Mapper.department(d);
    }

    @Transactional
    public DepartmentResponseDto setHead(Long departmentId, Long doctorId) {
        Department d = findDepartment(departmentId);
        Doctor doctor = findDoctor(doctorId);
        if (d.getDoctors().stream().noneMatch(x -> x.getId().equals(doctorId))) {
            throw new IllegalStateException("Add the doctor to the department before making them head");
        }
        d.setHeadDoctor(doctor);
        return Mapper.department(d);
    }

    @Transactional
    public void delete(Long departmentId) {
        departmentRepository.delete(findDepartment(departmentId));
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Department not found"));
    }

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
    }
}
