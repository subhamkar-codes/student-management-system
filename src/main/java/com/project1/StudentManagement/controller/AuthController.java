package com.project1.StudentManagement.controller;

import com.project1.StudentManagement.model.Users;
import com.project1.StudentManagement.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsersRepository usersRepository, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new Users());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") Users user,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        String rawPassword = user.getPassword() == null ? "" : user.getPassword();

        if (username.isEmpty() || rawPassword.isBlank()) {
            model.addAttribute("errorMessage", "Username and password are required.");
            return "register";
        }

        if (usersRepository.existsByUsername(username)) {
            model.addAttribute("errorMessage", "That username is already taken.");
            return "register";
        }

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setActive(true);
        usersRepository.save(user);

        redirectAttributes.addFlashAttribute("registeredSuccess", "Account created. Please log in.");
        return "redirect:/login";
    }
}