package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.Role;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceStudent {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {

        userRepository.findByPhoneNumber(req.getPhoneNumber()).ifPresent(u -> {
            throw new IllegalArgumentException("PHONE_ALREADY_EXISTS");
        });

        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .patronymic(req.getPatronymic())
                .phoneNumber(req.getPhoneNumber())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.student)
                .isActive(true)
                .build();

        user = userRepository.save(user);

        if (!studentRepository.existsByUserId(user.getId())) {
            Student student = new Student();
            student.setUser(user);
            student.setHours(0);
            student.setInstructor(null);
            studentRepository.save(student);
        }

        return tokenService.issueToken(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByPhoneNumber(req.getPhoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("USER_NOT_FOUND"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("WRONG_PASSWORD");
        }
        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new IllegalArgumentException("ACCOUNT_INACTIVE");
        }


        return tokenService.issueToken(user);
    }
}
