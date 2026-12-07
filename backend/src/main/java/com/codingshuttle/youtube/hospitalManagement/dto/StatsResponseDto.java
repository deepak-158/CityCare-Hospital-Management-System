package com.codingshuttle.youtube.hospitalManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class StatsResponseDto {
    private long patients;
    private long doctors;
    private long appointments;
    private List<BloodGroupCountResponseEntity> bloodGroups;
}
