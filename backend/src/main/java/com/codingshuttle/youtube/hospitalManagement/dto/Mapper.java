package com.codingshuttle.youtube.hospitalManagement.dto;

import com.codingshuttle.youtube.hospitalManagement.entity.*;

public final class Mapper {
    private Mapper() {}

    public static DoctorResponseDto doctor(Doctor d) {
        return new DoctorResponseDto(d.getId(), d.getName(), d.getSpecialization(), d.getEmail());
    }

    public static PatientResponseDto patient(Patient p) {
        PatientResponseDto r = new PatientResponseDto();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setEmail(p.getEmail());
        r.setGender(p.getGender());
        r.setBirthDate(p.getBirthDate());
        r.setBloodGroup(p.getBloodGroup());
        Insurance i = p.getInsurance();
        if (i != null) r.setInsurance(new InsuranceDto(i.getPolicyNumber(), i.getProvider(), i.getValidUntil()));
        return r;
    }

    public static AppointmentResponseDto appointment(Appointment a) {
        AppointmentResponseDto r = new AppointmentResponseDto();
        r.setId(a.getId());
        r.setAppointmentTime(a.getAppointmentTime());
        r.setReason(a.getReason());
        r.setStatus(a.getStatus().name());
        r.setDoctor(doctor(a.getDoctor()));
        r.setPatientId(a.getPatient().getId());
        r.setPatientName(a.getPatient().getName());
        return r;
    }

    public static DepartmentResponseDto department(Department d) {
        DepartmentResponseDto r = new DepartmentResponseDto();
        r.setId(d.getId());
        r.setName(d.getName());
        if (d.getHeadDoctor() != null) {
            r.setHeadDoctorId(d.getHeadDoctor().getId());
            r.setHeadDoctorName(d.getHeadDoctor().getName());
        }
        r.setDoctors(d.getDoctors().stream().map(Mapper::doctor).toList());
        return r;
    }
}
