package com.example.demo.controller;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.service.AuthServiceStudent;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/client/auth")
public class StudentAuthController {

    private final AuthServiceStudent authService;

    @PostMapping("/register")
    public AuthResponse register(
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam(required = false) String patronymic
    ) {
        RegisterRequest req = new RegisterRequest();
        req.setPhoneNumber(phone);
        req.setPassword(password);
        req.setFirstName(firstName);
        req.setLastName(lastName);
        req.setPatronymic(patronymic);

        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @RequestParam String phone,
            @RequestParam String password
    ) {
        LoginRequest req = new LoginRequest();
        req.setPhoneNumber(phone);
        req.setPassword(password);

        return authService.login(req);
    }
}
