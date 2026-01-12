package com.example.demo.service;


import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.Admin;
import com.example.demo.entity.AuthToken;
import com.example.demo.entity.Instructor;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.Role;
import com.example.demo.repository.AdminRepository;
import com.example.demo.repository.AuthTokenRepository;
import com.example.demo.repository.InstructorRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService{

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final InstructorRepository instructorRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        userRepository.findByPhoneNumber(req.getPhoneNumber()).ifPresent(u -> {
            throw new IllegalArgumentException("Телефон уже зарегистрирован");
        });

        Role role = (req.getRole() == null ? Role.user : req.getRole());


        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .patronymic(req.getPatronymic())
                .phoneNumber(req.getPhoneNumber())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(role)
                .isActive(true)
                .build();

        user = userRepository.save(user);

        if (role == Role.admin) {
            adminRepository.save(new Admin(null, user));
        } else if (role == Role.instructor) {
            Instructor instructor = new Instructor();
            instructor.setUser(user);
            instructorRepository.save(instructor);
        }

        return tokenService.issueToken(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByPhoneNumber(req.getPhoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("Неверный телефон или пароль"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный телефон или пароль");
        }
        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new IllegalArgumentException("Аккаунт неактивен");
        }


        return tokenService.issueToken(user);
    }
}

