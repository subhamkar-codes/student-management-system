package com.project1.StudentManagement.service;

import com.project1.StudentManagement.dto.StudentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    Page<StudentDTO> getStudents(String keyword, String status, Pageable pageable);

    StudentDTO getStudentById(Long id);

    StudentDTO getStudentByRegistrationNumber(String registrationNumber);

    StudentDTO createStudent(StudentDTO studentDTO);

    StudentDTO updateStudent(Long id, StudentDTO studentDTO);

    void deleteStudent(Long id);
}