package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.dto.StudentDTO;
import com.project1.StudentManagement.model.Enrollment;
import com.project1.StudentManagement.service.EnrollmentService;
import com.project1.StudentManagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;

    public StudentController(StudentService studentService,
                             EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public String listStudents(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "ALL") String status,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "id") String sortBy,
                               @RequestParam(defaultValue = "asc") String sortDir,
                               Model model) {

        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;

        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        Page<StudentDTO> studentPage = studentService.getStudents(keyword, status, pageable);

        model.addAttribute("studentsPage", studentPage);
        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("currentPage", studentPage.getNumber());
        model.addAttribute("totalPages", studentPage.getTotalPages());
        model.addAttribute("totalItems", studentPage.getTotalElements());
        model.addAttribute("pageSize", safeSize);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);

        return "students";
    }

    @GetMapping("/new")
    public String showAddStudentForm(Model model) {
        if (!model.containsAttribute("student")) {
            StudentDTO dto = new StudentDTO();
            dto.setActive(true);
            model.addAttribute("student", dto);
        }
        return "add-student";
    }

    @PostMapping("/save")
    public String saveStudent(@Valid @ModelAttribute("student") StudentDTO studentDTO,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return "add-student";
        }

        try {
            StudentDTO created = studentService.createStudent(studentDTO);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Student '" + created.getStudentName() + "' (" + created.getRegistrationNumber() + ") added successfully."
            );
            return "redirect:/students";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "add-student";
        }
    }

    @GetMapping("/view/{id}")
    public String viewStudent(@PathVariable Long id,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            StudentDTO student = studentService.getStudentById(id);
            List<Enrollment> enrolledCourses = enrollmentService.getEnrollmentsByStudentId(student.getId());

            model.addAttribute("student", student);
            model.addAttribute("enrolledCourses", enrolledCourses);
            return "view-student";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/students";
        }
    }

    @GetMapping("/view/by-reg")
    public String viewStudentByRegistrationNumber(@RequestParam("regNo") String regNo,
                                                  Model model,
                                                  RedirectAttributes redirectAttributes) {
        try {
            StudentDTO student = studentService.getStudentByRegistrationNumber(regNo);
            List<Enrollment> enrolledCourses = enrollmentService.getEnrollmentsByStudentId(student.getId());

            model.addAttribute("student", student);
            model.addAttribute("enrolledCourses", enrolledCourses);
            return "view-student";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/students";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditStudentForm(@PathVariable Long id,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        try {
            if (!model.containsAttribute("student")) {
                StudentDTO student = studentService.getStudentById(id);
                model.addAttribute("student", student);
            }
            return "edit-student";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/students";
        }
    }

    @PostMapping("/update/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") StudentDTO studentDTO,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (bindingResult.hasErrors()) {
            studentDTO.setId(id);
            return "edit-student";
        }

        try {
            StudentDTO updated = studentService.updateStudent(id, studentDTO);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Student '" + updated.getStudentName() + "' updated successfully."
            );
            return "redirect:/students";
        } catch (IllegalArgumentException ex) {
            studentDTO.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            return "edit-student";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/students";
    }
}