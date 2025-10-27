package com.example.onlinetutor.controllers;

import com.example.onlinetutor.model.User;
import com.example.onlinetutor.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class DashboardController {
    private final UserRepository userRepository;

    public DashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        model.addAttribute("currentUsername", currentUser.getUsername());

        boolean isTeacher = currentUser.getRole().equalsIgnoreCase("TEACHER");
        model.addAttribute("isTeacher", isTeacher);

        if (isTeacher) {
            model.addAttribute("students", userRepository.findByRole("STUDENT"));
        } else {
            model.addAttribute("teachers", userRepository.findByRole("TEACHER"));
        }

        return "dashboard";
    }
}