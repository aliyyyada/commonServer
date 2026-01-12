package com.example.demo.controller;


import com.example.demo.entity.User;
import com.example.demo.service.ProfileServiceStudent;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/client/profile")
public class StudentProfileController{

    private final ProfileServiceStudent profileService;

    @GetMapping
    public User get(@AuthenticationPrincipal User user) {
        return profileService.getProfile(user);
    }

    @PostMapping("/avatar")
    public User uploadAvatar(@AuthenticationPrincipal User user,
                             @RequestParam("file") MultipartFile file) {
        return profileService.uploadAvatar(user, file);
    }

    @PutMapping
    public User update(@AuthenticationPrincipal User user,
                       @RequestBody User patch,
                       @RequestParam(required = false) String newPassword) {
        return profileService.updateProfile(user, patch, newPassword);
    }
}
