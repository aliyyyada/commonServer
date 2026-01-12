package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
@RequiredArgsConstructor
public class ProfileServiceStudent {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public User getProfile(User authUser) {
        return userRepository.findById(authUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("USER_NOT_FOUND"));
    }

    @Transactional
    public User uploadAvatar(User authUser, MultipartFile file) {
        User u = userRepository.findById(authUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("USER_NOT_FOUND"));

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("FILE_EMPTY");
        }

        Path uploadDir = Paths.get("uploads", "avatars");
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("UPLOAD_DIR_ERROR", e);
        }

        String original = file.getOriginalFilename() == null ? "avatar.jpg" : file.getOriginalFilename();
        String ext = ".jpg";
        int dot = original.lastIndexOf('.');
        if (dot >= 0 && dot < original.length() - 1) ext = original.substring(dot);

        String filename = "u" + u.getId() + "_" + System.currentTimeMillis() + ext;
        Path target = uploadDir.resolve(filename);

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("UPLOAD_SAVE_ERROR", e);
        }

        u.setAvatarUrl("/uploads/avatars/" + filename);
        return userRepository.save(u);
    }

    @Transactional
    public User updateProfile(User authUser, User patch, String newPassword) {
        User u = userRepository.findById(authUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("USER_NOT_FOUND"));

        if (patch != null) {
            if (patch.getFirstName() != null) u.setFirstName(patch.getFirstName());
            if (patch.getLastName() != null) u.setLastName(patch.getLastName());
            if (patch.getPatronymic() != null) u.setPatronymic(patch.getPatronymic());
            if (patch.getEmail() != null) u.setEmail(patch.getEmail());

            // phoneNumber — только если не занят другим
            if (patch.getPhoneNumber() != null && !patch.getPhoneNumber().equals(u.getPhoneNumber())) {
                if (userRepository.existsByPhoneNumber(patch.getPhoneNumber())) {
                    throw new IllegalArgumentException("PHONE_ALREADY_EXISTS");
                }
                u.setPhoneNumber(patch.getPhoneNumber());
            }


        }

        if (newPassword != null && !newPassword.isBlank()) {
            u.setPassword(passwordEncoder.encode(newPassword));
        }

        return userRepository.save(u);
    }
}
