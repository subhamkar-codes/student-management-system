package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.dto.CourseDTO;
import com.project1.StudentManagement.model.Courses;
import com.project1.StudentManagement.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String listCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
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
            return "add-course";
        }

        try {
            courseService.createCourse(courseDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Course created successfully.");
            return "redirect:/courses";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "add-course";
        }
    }

    @GetMapping("/view/{id}")
    public String viewCourse(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("course", courseService.getCourseById(id));
            return "view-course";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/courses";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditCourse(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Courses course = courseService.getCourseById(id);
            CourseDTO dto = new CourseDTO();
            dto.setCourseCode(course.getCourseCode());
            dto.setCourseName(course.getCourseName());
            dto.setDuration(course.getDuration());
            dto.setFee(course.getFee());
            dto.setDescription(course.getDescription());
            dto.setActive(course.isActive());

            model.addAttribute("course", dto);
            model.addAttribute("courseId", id);
            return "edit-course";
        } catch (IllegalArgumentException ex) {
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
            model.addAttribute("courseId", id);
            return "edit-course";
        }

        try {
            courseService.updateCourse(id, courseDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Course updated successfully.");
            return "redirect:/courses";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("courseId", id);
            return "edit-course";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courseService.deleteCourseById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/courses";
    }
}