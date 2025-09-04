package com.example.emailagent.controller;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.emailagent.service.EmailService;
import com.example.emailagent.service.OpenAIService;

import jakarta.mail.MessagingException;

@RestController
@RequestMapping("/api/email")
public class EmailController {
    @Autowired
    private EmailService emailService;
    @Autowired
    private OpenAIService openAIService;

    @PostMapping("/send")
    public String sendEmail(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam(required = false) String body,
            @RequestParam(required = false) MultipartFile[] attachments,
            @RequestParam(required = false) String openAIPrompt
    ) throws MessagingException, IOException {
        String emailBody = body;
        if (emailBody == null && openAIPrompt != null) {
            emailBody = openAIService.generateEmailBody(openAIPrompt);
        }
        List<String> attachmentPaths = new ArrayList<>();
        if (attachments != null) {
            for (MultipartFile file : attachments) {
                File temp = File.createTempFile("attach_", file.getOriginalFilename());
                file.transferTo(temp);
                attachmentPaths.add(temp.getAbsolutePath());
            }
        }
        emailService.sendEmailWithAttachments(to, subject, emailBody, attachmentPaths);
        return "Email sent successfully!";
    }
}
