package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.dto.DashboardProgramDTO;
import com.project1.StudentManagement.dto.EnrollmentDTO;
import com.project1.StudentManagement.repository.CourseRepository;
import com.project1.StudentManagement.repository.EnrollmentRepository;
import com.project1.StudentManagement.repository.StudentRepository;
import com.project1.StudentManagement.service.EnrollmentService;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentService enrollmentService;

    public DashboardController(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            EnrollmentService enrollmentService) {

        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // 1. Dashboard statistics

        long totalStudents = studentRepository.count();

        long activeCourses = courseRepository.countByActiveTrue();

        long totalEnrollments = enrollmentRepository.count();

        long totalPrograms = studentRepository.countDistinctPrograms();


        // 2. Recent enrollments

        List<EnrollmentDTO> recentEnrollments = enrollmentService
                .getFilteredEnrollments(
                        null,
                        null,
                        PageRequest.of(
                                0,
                                5,
                                Sort.by(Sort.Direction.DESC, "enrolledAt")
                        )
                )
                .getContent();


        // 3. Students by program

        List<DashboardProgramDTO> programs =
                studentRepository.getProgramStatistics()
                        .stream()
                        .map(row -> new DashboardProgramDTO(
                                (String) row[0],
                                ((Number) row[1]).longValue(),
                                ((Number) row[2]).longValue()
                        ))
                        .toList();


        // 4. Send data to Thymeleaf

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("activeCourses", activeCourses);
        model.addAttribute("totalEnrollments", totalEnrollments);
        model.addAttribute("totalPrograms", totalPrograms);

        model.addAttribute("recentEnrollments", recentEnrollments);
        model.addAttribute("programs", programs);

        return "dashboard";
    }
}