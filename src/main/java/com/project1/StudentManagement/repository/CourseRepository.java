package com.project1.StudentManagement.repository;

import com.project1.StudentManagement.model.Courses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Courses, Long> {

    boolean existsByCourseCode(String courseCode);

    boolean existsByCourseCodeAndIdNot(String courseCode, Long id);

    Optional<Courses> findByCourseCode(String courseCode);


    // Active and inactive courses

    List<Courses> findByActiveTrue();

    List<Courses> findByActive(boolean active);

    Page<Courses> findByActive(boolean active, Pageable pageable);


    // Dashboard statistics

    long countByActiveTrue();


    // Course search

    Page<Courses> findByCourseCodeContainingIgnoreCaseOrCourseNameContainingIgnoreCase(
            String courseCode,
            String courseName,
            Pageable pageable);


    @Query("""
            SELECT c FROM Courses c
            WHERE (:active IS NULL OR c.active = :active)
              AND (
                :keyword IS NULL OR :keyword = ''
                OR LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(c.courseName) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            """)
    Page<Courses> searchCourses(
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable);

}