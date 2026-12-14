package com.project1.StudentManagement.service;

import com.project1.StudentManagement.dto.EnrollmentDTO;
import com.project1.StudentManagement.model.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EnrollmentService {

    Enrollment enrollStudent(Long studentId, Long courseId, String status);

    Page<Enrollment> getEnrollments(String status, Pageable pageable);

    Page<EnrollmentDTO> getFilteredEnrollments(Long courseId, String program, Pageable pageable);

    Enrollment getEnrollmentById(Long id);

    EnrollmentDTO getEnrollmentDTOById(Long id);

    Enrollment updateEnrollmentStatus(Long id, String status);

    void deleteEnrollment(Long id);

    List<Enrollment> getEnrollmentsByStudentId(Long studentId);

    List<Enrollment> getEnrollmentsByCourseId(Long courseId);
}