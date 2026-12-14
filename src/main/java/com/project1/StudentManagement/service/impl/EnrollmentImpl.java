package com.project1.StudentManagement.service.impl;

import com.project1.StudentManagement.dto.EnrollmentDTO;
import com.project1.StudentManagement.model.Courses;
import com.project1.StudentManagement.model.Enrollment;
import com.project1.StudentManagement.model.Students;
import com.project1.StudentManagement.repository.CourseRepository;
import com.project1.StudentManagement.repository.EnrollmentRepository;
import com.project1.StudentManagement.repository.StudentRepository;
import com.project1.StudentManagement.service.EnrollmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EnrollmentImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentImpl(EnrollmentRepository enrollmentRepository,
                          StudentRepository studentRepository,
                          CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public Enrollment enrollStudent(Long studentId, Long courseId, String status) {
        Students student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + studentId));

        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));

        if (enrollmentRepository.existsByStudent_IdAndCourse_Id(studentId, courseId)) {
            throw new IllegalArgumentException("Student is already enrolled in this course.");
        }

        String finalStatus = (status == null || status.isBlank()) ? "ENROLLED" : status.trim();
        Enrollment enrollment = new Enrollment(student, course, finalStatus);
        return enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enrollment> getEnrollments(String status, Pageable pageable) {
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status.trim())) {
            return enrollmentRepository.findByStatus(status.trim(), pageable);
        }
        return enrollmentRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EnrollmentDTO> getFilteredEnrollments(Long courseId, String program, Pageable pageable) {
        String cleanProgram = (program != null && !program.isBlank()) ? program.trim() : null;
        return enrollmentRepository.findFilteredEnrollments(courseId, cleanProgram, pageable)
                .map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentDTO getEnrollmentDTOById(Long id) {
        return toDTO(getEnrollmentById(id));
    }

    @Override
    public Enrollment updateEnrollmentStatus(Long id, String status) {
        Enrollment enrollment = getEnrollmentById(id);
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status must not be blank.");
        }
        enrollment.setStatus(status.trim());
        return enrollmentRepository.save(enrollment);
    }

    @Override
    public void deleteEnrollment(Long id) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollmentRepository.delete(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByStudentId(Long studentId) {
        return enrollmentRepository.findByStudent_Id(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByCourseId(Long courseId) {
        return enrollmentRepository.findByCourse_Id(courseId);
    }

    private EnrollmentDTO toDTO(Enrollment enrollment) {
        Students student = enrollment.getStudent();
        Courses course = enrollment.getCourse();

        Long studentId = student != null ? student.getId() : null;
        String studentName = student != null ? student.getStudentName() : null;
        String program = student != null ? student.getProgram() : null;

        Long courseId = course != null ? course.getId() : null;
        String courseCode = course != null ? course.getCourseCode() : null;
        String courseName = course != null ? course.getCourseName() : null;

        return new EnrollmentDTO(
                enrollment.getId(),
                studentId,
                studentName,
                program,
                courseId,
                courseCode,
                courseName,
                null,
                enrollment.getStatus(),
                null,
                enrollment.getEnrolledAt()
        );
    }
}