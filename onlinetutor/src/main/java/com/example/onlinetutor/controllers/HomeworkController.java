package com.example.onlinetutor.controllers;

import com.example.onlinetutor.model.Homework;
import com.example.onlinetutor.model.HomeworkResponse;
import com.example.onlinetutor.model.User;
import com.example.onlinetutor.repository.HomeworkRepository;
import com.example.onlinetutor.repository.HomeworkResponseRepository;
import com.example.onlinetutor.repository.UserRepository;
import com.example.onlinetutor.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.security.Principal;
import java.time.LocalDateTime;
import java.nio.file.Path;
import java.nio.file.Paths;


@Controller
@RequestMapping("/homework")
public class HomeworkController {
    private final HomeworkRepository homeworkRepository;
    private final HomeworkResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public HomeworkController(HomeworkRepository homeworkRepository,
                              HomeworkResponseRepository responseRepository,
                              UserRepository userRepository,
                              FileStorageService fileStorageService) {
        this.homeworkRepository = homeworkRepository;
        this.responseRepository = responseRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/create")
    @PreAuthorize("hasRole('TEACHER')")
    public String showCreateForm(Model model) {
        model.addAttribute("homework", new Homework());
        model.addAttribute("students", userRepository.findByRole("STUDENT"));
        return "homework/create";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('TEACHER')")
    public String createHomework(@ModelAttribute Homework homework,
                                 @RequestParam Long studentId,
                                 Principal principal) {
        User teacher = userRepository.findByUsername(principal.getName()).orElseThrow();
        User student = userRepository.findById(studentId).orElseThrow();

        homework.setTeacher(teacher);
        homework.setStudent(student);
        homework.setCompleted(false);

        homeworkRepository.save(homework);
        return "redirect:/homework/teacher";
    }

    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER')")
    public String teacherHomeworks(Principal principal, Model model) {
        User teacher = userRepository.findByUsername(principal.getName()).orElseThrow();
        model.addAttribute("homeworks", homeworkRepository.findByTeacher(teacher));
        return "homework/teacher-list";
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public String studentHomeworks(Principal principal, Model model) {
        User student = userRepository.findByUsername(principal.getName()).orElseThrow();
        model.addAttribute("homeworks", homeworkRepository.findByStudent(student));
        return "homework/student-list";
    }

    @GetMapping("/response/{homeworkId}")
    @PreAuthorize("hasRole('STUDENT')")
    public String showResponseForm(@PathVariable Long homeworkId, Model model) {
        Homework homework = homeworkRepository.findById(homeworkId).orElseThrow();
        model.addAttribute("homework", homework);
        model.addAttribute("response", new HomeworkResponse());
        return "homework/response";
    }

    @PostMapping("/response/{homeworkId}")
    @PreAuthorize("hasRole('STUDENT')")
    public String submitResponse(@PathVariable Long homeworkId,
                                 @ModelAttribute HomeworkResponse response,
                                 @RequestParam(required = false) MultipartFile file,
                                 Principal principal) throws IOException {
        Homework homework = homeworkRepository.findById(homeworkId).orElseThrow();
        User student = userRepository.findByUsername(principal.getName()).orElseThrow();

        if (!homework.getStudent().equals(student)) {
            throw new AccessDeniedException("Это не ваше задание");
        }

        if (file != null && !file.isEmpty()) {
            String fileName = fileStorageService.storeFile(file);
            response.setFileName(file.getOriginalFilename());
            response.setFileType(file.getContentType());
            response.setFilePath(fileName);
        }

        response.setSubmittedAt(LocalDateTime.now());
        response.setHomework(homework);
        responseRepository.save(response);

        homework.setCompleted(true);
        homeworkRepository.save(homework);

        return "redirect:/homework/student";
    }

    @GetMapping("/download/{responseId}")
    public ResponseEntity<Resource> downloadHomeworkFile(@PathVariable Long responseId) throws IOException {
        HomeworkResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Ответ не найден"));


        Path testPath = Paths.get("uploads/homeworks/fa0b6154-8a93-4bba-b8b9-eba2e63b62d0_cbc.txt").resolve(response.getFilePath()).toAbsolutePath();
        System.out.println("[DEBUG] Проверка файла:");
        System.out.println("• Путь из БД: " + response.getFilePath());
        System.out.println("• Полный путь: " + testPath);
        System.out.println("• Файл существует: " + Files.exists(testPath));
        System.out.println("• Размер файла: " + (Files.exists(testPath) ? Files.size(testPath) + " байт" : "N/A"));

        try {
            Resource resource = fileStorageService.loadFileAsResource(response.getFilePath());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + response.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(response.getFileType()))
                    .body(resource);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден", e);
        }
    }
}
