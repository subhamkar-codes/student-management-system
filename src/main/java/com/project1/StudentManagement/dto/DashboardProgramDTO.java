package com.project1.StudentManagement.dto;

public record DashboardProgramDTO(
        String program,
        long studentCount,
        long courseCount
) {
}