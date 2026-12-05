package com.placement.tracker.controller;

import com.placement.tracker.repository.UserRepository;
import com.placement.tracker.service.RegisterForm;
import com.placement.tracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final UserService userService;
    private final UserRepository users;

    public AuthController(UserService userService, UserRepository users) {
        this.userService = userService;
        this.users = users;
    }

    @GetMapping("/")
    public String home() { return "index"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        if (form.getEmail() != null && users.existsByEmail(form.getEmail().trim().toLowerCase())) {
            result.rejectValue("email", "dup", "An account with this email already exists");
        }
        if (result.hasErrors()) return "register";
        userService.registerStudent(form);
        return "redirect:/login?registered";
    }
}
