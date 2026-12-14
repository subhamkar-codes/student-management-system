package com.project1.StudentManagement.controller;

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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private static final List<String> KNOWN_PROGRAMS = List.of(
            "BCA",
            "MCA",
            "B.Sc IT",
            "B.Tech CSE",
            "B.Tech IT",
            "B.Tech ECE",
            "M.Tech CSE",
            "Diploma in IT"
    );

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentService enrollmentService;

    public DashboardController(StudentRepository studentRepository,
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
        long totalStudents = studentRepository.count();
        long totalCourses = courseRepository.count();
        long totalEnrollments = enrollmentRepository.count();

        List<EnrollmentDTO> recentEnrollments = enrollmentService
                .getFilteredEnrollments(
                        null,
                        null,
                        PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "enrolledAt"))
                )
                .getContent();

        Map<String, Long> enrollmentsByProgram = new LinkedHashMap<>();
        for (String program : KNOWN_PROGRAMS) {
            long count = enrollmentService
                    .getFilteredEnrollments(null, program, PageRequest.of(0, 1))
                    .getTotalElements();
            enrollmentsByProgram.put(program, count);
        }

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalCourses", totalCourses);
        model.addAttribute("totalEnrollments", totalEnrollments);
        model.addAttribute("totalPrograms", KNOWN_PROGRAMS.size());
        model.addAttribute("recentEnrollments", recentEnrollments);
        model.addAttribute("enrollmentsByProgram", enrollmentsByProgram);

        return "dashboard";
    }
}