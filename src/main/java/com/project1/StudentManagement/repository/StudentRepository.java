package com.project1.StudentManagement.repository;

import com.project1.StudentManagement.model.Students;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Students, Long> {

    Optional<Students> findByRegistrationNumber(String registrationNumber);

    Optional<Students> findByRegistrationNumberIgnoreCase(String registrationNumber);

    Optional<Students> findByEmailIgnoreCase(String email);

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(
            String registrationNumber, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Page<Students> findByActive(boolean active, Pageable pageable);


    // Search and filter students

    @Query("""
            SELECT s FROM Students s
            WHERE (:active IS NULL OR s.active = :active)
              AND (
                    :keyword IS NULL OR :keyword = '' OR
                    LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(s.registrationNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(s.program, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(s.semester, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """)
    Page<Students> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable);


    // Count distinct programs

    @Query("""
            SELECT COUNT(DISTINCT TRIM(s.program))
            FROM Students s
            WHERE s.program IS NOT NULL
              AND TRIM(s.program) <> ''
            """)
    long countDistinctPrograms();


    // Student and enrolled-course statistics by program

    @Query("""
            SELECT TRIM(s.program),
                   COUNT(DISTINCT s.id),
                   COUNT(DISTINCT e.course.id)
            FROM Students s
            LEFT JOIN Enrollment e ON e.student = s
            WHERE s.program IS NOT NULL
              AND TRIM(s.program) <> ''
            GROUP BY TRIM(s.program)
            ORDER BY TRIM(s.program)
            """)
    List<Object[]> getProgramStatistics();

}