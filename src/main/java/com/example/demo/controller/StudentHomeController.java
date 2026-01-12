package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.HomeServiceStudent;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/client/home")
public class StudentHomeController {

    private final HomeServiceStudent homeService;

    @GetMapping
    public Map<String, Object> home(@AuthenticationPrincipal User user) {
        return homeService.home(user);
    }
}
