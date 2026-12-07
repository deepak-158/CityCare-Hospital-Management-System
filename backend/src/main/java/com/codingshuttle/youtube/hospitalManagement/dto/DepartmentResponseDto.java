package com.codingshuttle.youtube.hospitalManagement.dto;

import lombok.Data;

import java.util.List;

@Data
public class DepartmentResponseDto {
    private Long id;
    private String name;
    private Long headDoctorId;
    private String headDoctorName;
    private List<DoctorResponseDto> doctors;
}
