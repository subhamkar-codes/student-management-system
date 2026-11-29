package com.project1.StudentManagement.repository;

import com.project1.StudentManagement.model.Courses;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<Courses, Long> {

    boolean existsByCourseCode(String courseCode);

    boolean existsByCourseCodeAndIdNot(String courseCode, Long id);

    Optional<Courses> findByCourseCode(String courseCode);
}