package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.dto.CourseDTO;
import com.project1.StudentManagement.service.CourseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String listCourses(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false, defaultValue = "all") String status,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model) {
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > 100) ? 10 : size;

        String normalizedStatus = (status == null) ? "all" : status.trim().toLowerCase();
        Boolean activeFilter = switch (normalizedStatus) {
            case "active" -> Boolean.TRUE;
            case "inactive" -> Boolean.FALSE;
            default -> {
                normalizedStatus = "all";
                yield null;
            }
        };

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id").descending());
        Page<CourseDTO> coursePage = courseService.searchCourses(keyword, activeFilter, pageable);

        log.debug("Rendering courses list - keyword: '{}', status: '{}', page: {}/{}",
                keyword, normalizedStatus, coursePage.getNumber() + 1, Math.max(coursePage.getTotalPages(), 1));

        model.addAttribute("coursePage", coursePage);
        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("status", normalizedStatus);
        model.addAttribute("currentPage", coursePage.getNumber());
        model.addAttribute("totalPages", coursePage.getTotalPages());
        model.addAttribute("totalItems", coursePage.getTotalElements());
        model.addAttribute("pageSize", safeSize);

        return "courses";
    }

    @GetMapping("/new")
    public String showCreateCourse(Model model) {
        model.addAttribute("course", new CourseDTO());
        return "add-course";
    }

    @PostMapping("/save")
    public String saveCourse(@Valid @ModelAttribute("course") CourseDTO courseDTO,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed while creating course with code: {}", courseDTO.getCourseCode());
            return "add-course";
        }

        try {
            courseService.createCourse(courseDTO);
            log.info("Created course with code: {}", courseDTO.getCourseCode());
            redirectAttributes.addFlashAttribute("successMessage", "Course created successfully.");
            return "redirect:/courses";
        } catch (IllegalArgumentException ex) {
            log.warn("Failed to create course (code: {}): {}", courseDTO.getCourseCode(), ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "add-course";
        }
    }

    @GetMapping("/view/by-code")
    public String viewCourseByCode(@RequestParam(required = false) String courseCode,
                                   RedirectAttributes redirectAttributes) {
        if (courseCode == null || courseCode.isBlank()) {
            log.warn("Empty course code submitted for quick jump");
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a course code to search.");
            return "redirect:/courses";
        }

        try {
            Long courseId = courseService.getCourseIdByCode(courseCode);
            log.info("Jumping to course id {} for code '{}'", courseId, courseCode.trim().toUpperCase());
            return "redirect:/courses/view/" + courseId;
        } catch (IllegalArgumentException ex) {
            log.warn("Quick jump failed for course code '{}': {}", courseCode, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/courses";
        }
    }

    @GetMapping("/view/{id}")
    public String viewCourse(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            CourseDTO course = courseService.getCourseById(id);
            model.addAttribute("course", course);
            model.addAttribute("courseId", id);
            return "view-course";
        } catch (IllegalArgumentException ex) {
            log.warn("Failed to load course for view (id: {}): {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/courses";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditCourse(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            CourseDTO courseDTO = courseService.getCourseById(id);
            model.addAttribute("course", courseDTO);
            model.addAttribute("courseId", id);
            return "edit-course";
        } catch (IllegalArgumentException ex) {
            log.warn("Failed to load course for edit (id: {}): {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/courses";
        }
    }

    @PostMapping("/update/{id}")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("course") CourseDTO courseDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            log.warn("Validation failed while updating course (id: {})", id);
            model.addAttribute("courseId", id);
            return "edit-course";
        }

        try {
            courseService.updateCourse(id, courseDTO);
            log.info("Updated course (id: {}, code: {})", id, courseDTO.getCourseCode());
            redirectAttributes.addFlashAttribute("successMessage", "Course updated successfully.");
            return "redirect:/courses";
        } catch (IllegalArgumentException ex) {
            log.warn("Failed to update course (id: {}): {}", id, ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("courseId", id);
            return "edit-course";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courseService.deleteCourseById(id);
            log.info("Deleted course (id: {})", id);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully.");
        } catch (IllegalArgumentException ex) {
            log.warn("Failed to delete course (id: {}): {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/courses";
    }
}