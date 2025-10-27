package com.example.onlinetutor.controllers;

import com.example.onlinetutor.model.Grade;
import com.example.onlinetutor.model.User;
import com.example.onlinetutor.repository.GradeRepository;
import com.example.onlinetutor.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/grades")
public class GradeController {
    private final GradeRepository gradeRepository;
    private final UserRepository userRepository;

    public GradeController(GradeRepository gradeRepository, UserRepository userRepository) {
        this.gradeRepository = gradeRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showGrades(Model model, Principal principal) {
        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        boolean isTeacher = currentUser.getRole().equalsIgnoreCase("TEACHER");

        model.addAttribute("isTeacher", isTeacher);
        if (isTeacher) {
            model.addAttribute("grades", gradeRepository.findByTeacher(currentUser));
            model.addAttribute("students", userRepository.findByRole("STUDENT"));
        } else {
            model.addAttribute("grades", gradeRepository.findByStudent(currentUser));
        }

        return "grades";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('TEACHER')")
    public String showAddForm(Model model) {
        model.addAttribute("grade", new Grade());
        model.addAttribute("students", userRepository.findByRole("STUDENT"));
        return "add-grade";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('TEACHER')")
    public String addGrade(@ModelAttribute Grade grade,
                           @RequestParam("studentId") Long studentId,
                           Principal principal) {
        User teacher = userRepository.findByUsername(principal.getName()).orElseThrow();
        User student = userRepository.findById(studentId).orElseThrow();

        grade.setTeacher(teacher);
        grade.setStudent(student);
        grade.setDate(LocalDate.now());
        gradeRepository.save(grade);

        return "redirect:/grades";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public String deleteGrade(@PathVariable Long id, Authentication auth) {
        Grade grade = gradeRepository.findById(id).orElseThrow();

        if (!grade.getTeacher().getUsername().equals(auth.getName())) {
            return "redirect:/grades?error=not_authorized";
        }

        gradeRepository.delete(grade);
        return "redirect:/grades";
    }
}