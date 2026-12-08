package com.project1.StudentManagement.service;

import com.project1.StudentManagement.dto.CourseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CourseService {

    List<CourseDTO> getAllCourses();

    Page<CourseDTO> searchCourses(String keyword, Boolean active, Pageable pageable);

    CourseDTO getCourseById(Long id);

    Long getCourseIdByCode(String courseCode);

    CourseDTO createCourse(CourseDTO courseDTO);

    CourseDTO updateCourse(Long id, CourseDTO courseDTO);

    void deleteCourseById(Long id);
}