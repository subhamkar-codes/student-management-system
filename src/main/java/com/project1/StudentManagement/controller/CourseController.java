package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.dto.CourseDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/course")
public class CourseController {

    @GetMapping ("/new")
    public String showCreateCourse(Model model){
        model.addAttribute("courseDto" , new CourseDTO());
        return "add-course";
    }
}
