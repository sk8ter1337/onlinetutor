package com.example.onlinetutor.controllers;

import com.example.onlinetutor.model.Message;
import com.example.onlinetutor.model.User;
import com.example.onlinetutor.repository.MessageRepository;
import com.example.onlinetutor.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/chat")
public class ChatController {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public ChatController(MessageRepository messageRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showChat(@RequestParam Long withUserId,
                           Authentication authentication,
                           Model model) {
        User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
        User withUser = userRepository.findById(withUserId).orElseThrow();

        List<Message> messages = messageRepository.findConversation(currentUser, withUser);

        model.addAttribute("messages", messages);
        model.addAttribute("newMessage", new Message());
        model.addAttribute("withUser", withUser);
        model.addAttribute("currentUsername", currentUser.getUsername()); // Более надежно, чем authentication.getName()
        model.addAttribute("isTeacher", currentUser.getRole().equals("TEACHER"));

        return "chat";
    }

    @PostMapping("/send")
    public String sendMessage(@RequestParam("content") String content,
                              @RequestParam Long receiverId,
                              Authentication authentication) {
        User sender = userRepository.findByUsername(authentication.getName()).orElseThrow();
        User receiver = userRepository.findById(receiverId).orElseThrow();

        Message newMessage = new Message();
        newMessage.setContent(content);
        newMessage.setSender(sender);
        newMessage.setReceiver(receiver);
        newMessage.setTimestamp(LocalDateTime.now());

        messageRepository.save(newMessage);

        return "redirect:/chat?withUserId=" + receiverId;
    }
}