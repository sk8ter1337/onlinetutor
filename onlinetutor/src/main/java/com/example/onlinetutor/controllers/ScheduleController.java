package com.example.onlinetutor.controllers;

import com.example.onlinetutor.model.Schedule;
import com.example.onlinetutor.model.User;
import com.example.onlinetutor.repository.ScheduleRepository;
import com.example.onlinetutor.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;

    public ScheduleController(ScheduleRepository scheduleRepository, UserRepository userRepository) {
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String viewSchedule(Model model, Authentication auth) {
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        boolean isTeacher = user.getRole().equals("TEACHER");

        model.addAttribute("schedule", isTeacher
                ? scheduleRepository.findByTeacherUsername(username)
                : scheduleRepository.findAll());
        model.addAttribute("isTeacher", isTeacher);
        model.addAttribute("newSchedule", new Schedule());

        return "schedule";
    }

    @PostMapping("/add")
    public String addSchedule(@ModelAttribute Schedule newSchedule, Authentication auth) {
        String username = auth.getName();
        User teacher = userRepository.findByUsername(username).orElseThrow();

        if (!teacher.getRole().equals("TEACHER")) {
            return "redirect:/schedule?error=not_authorized";
        }

        newSchedule.setTeacher(teacher);
        scheduleRepository.save(newSchedule);
        return "redirect:/schedule";
    }

    @PostMapping("/delete/{id}")
    public String deleteSchedule(@PathVariable Long id, Authentication auth) {
        String username = auth.getName();
        Schedule schedule = scheduleRepository.findById(id).orElseThrow();

        if (!schedule.getTeacher().getUsername().equals(username)) {
            return "redirect:/schedule?error=not_authorized";
        }

        scheduleRepository.delete(schedule);
        return "redirect:/schedule";
    }
}
