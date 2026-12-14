package com.project1.StudentManagement.repository;

import com.project1.StudentManagement.model.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);

    List<Enrollment> findByStudent_Id(Long studentId);

    List<Enrollment> findByCourse_Id(Long courseId);

    Page<Enrollment> findByStatus(String status, Pageable pageable);

    @Query("""
           SELECT e FROM Enrollment e
           JOIN e.student s
           JOIN e.course c
           WHERE (:courseId IS NULL OR c.id = :courseId)
             AND (:program IS NULL OR :program = '' OR s.program = :program)
           """)
    Page<Enrollment> findFilteredEnrollments(@Param("courseId") Long courseId,
                                             @Param("program") String program,
                                             Pageable pageable);
}