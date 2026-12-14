package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.dto.CourseDTO;
import com.project1.StudentManagement.dto.EnrollmentDTO;
import com.project1.StudentManagement.dto.StudentDTO;
import com.project1.StudentManagement.model.Enrollment;
import com.project1.StudentManagement.service.CourseService;
import com.project1.StudentManagement.service.EnrollmentService;
import com.project1.StudentManagement.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentController(EnrollmentService enrollmentService,
                                StudentService studentService,
                                CourseService courseService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping
    public String listEnrollments(@RequestParam(required = false) Long courseId,
                                  @RequestParam(required = false) String program,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  Model model) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "enrolledAt"));
        Page<EnrollmentDTO> enrollmentPage = enrollmentService.getFilteredEnrollments(courseId, program, pageable);
        List<CourseDTO> courses = courseService.getAllCourses();

        model.addAttribute("enrollments", enrollmentPage.getContent());
        model.addAttribute("courses", courses);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("program", (program != null && !program.isBlank()) ? program.trim() : "");
        model.addAttribute("currentPage", enrollmentPage.getNumber());
        model.addAttribute("pageSize", enrollmentPage.getSize());
        model.addAttribute("totalPages", enrollmentPage.getTotalPages());
        model.addAttribute("totalItems", enrollmentPage.getTotalElements());

        return "enrolled-students";
    }

    @GetMapping("/new")
    public String showEnrollForm(Model model) {
        List<StudentDTO> students = studentService
                .getStudents(null, "ACTIVE", PageRequest.of(0, 500, Sort.by("studentName")))
                .getContent();
        List<CourseDTO> courses = courseService.getAllCourses();

        model.addAttribute("students", students);
        model.addAttribute("courses", courses);
        return "enroll-course";
    }

    @PostMapping
    public String enrollStudent(@RequestParam Long studentId,
                                @RequestParam Long courseId,
                                @RequestParam(required = false) String term,
                                @RequestParam(required = false) String status,
                                RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.enrollStudent(studentId, courseId, status);
            redirectAttributes.addFlashAttribute("successMessage", "Student enrolled in course successfully.");
            return "redirect:/enrollments";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/enrollments/new";
        }
    }

    @GetMapping("/student/{studentId}")
    public String viewStudentEnrolledCourses(@PathVariable Long studentId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             Model model,
                                             RedirectAttributes redirectAttributes) {
        try {
            int safePage = Math.max(page, 0);
            int safeSize = (size <= 0 || size > 100) ? 10 : size;

            StudentDTO student = studentService.getStudentById(studentId);
            List<Enrollment> allEnrollments = enrollmentService.getEnrollmentsByStudentId(studentId);

            int totalItems = allEnrollments.size();
            int totalPages = (int) Math.ceil((double) totalItems / safeSize);
            int fromIndex = Math.min(safePage * safeSize, totalItems);
            int toIndex = Math.min(fromIndex + safeSize, totalItems);
            List<Enrollment> pageContent = allEnrollments.subList(fromIndex, toIndex);

            model.addAttribute("student", student);
            model.addAttribute("enrollments", pageContent);
            model.addAttribute("currentPage", safePage);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("totalItems", (long) totalItems);
            model.addAttribute("pageSize", safeSize);

            return "enrolled-courses";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/enrollments";
        }
    }

    @GetMapping("/{id}")
    public String viewEnrollmentDetails(@PathVariable Long id,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        try {
            EnrollmentDTO enrollment = enrollmentService.getEnrollmentDTOById(id);
            model.addAttribute("enrollment", enrollment);
            return "enrollment-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/enrollments";
        }
    }

    @PostMapping("/{id}/withdraw")
    public String withdrawStudent(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.updateEnrollmentStatus(id, "WITHDRAWN");
            redirectAttributes.addFlashAttribute("successMessage", "Student status updated to WITHDRAWN.");
            return "redirect:/enrollments/" + id;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/enrollments";
        }
    }
}