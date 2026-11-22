package com.project1.StudentManagement.repository;

import com.project1.StudentManagement.model.Courses;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Courses, Long> {



}
