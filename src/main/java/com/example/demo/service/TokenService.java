package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.entity.AuthToken;
import com.example.demo.entity.User;
import com.example.demo.repository.AuthTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final AuthTokenRepository authTokenRepository;

    @Transactional
    public AuthResponse issueToken(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");

        AuthToken authToken = new AuthToken();
        authToken.setToken(token);
        authToken.setUser(user);
        authToken.setCreatedAt(LocalDateTime.now());
        authToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        authTokenRepository.save(authToken);

        return new AuthResponse(
                token,
                user.getId(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getPatronymic()
        );
    }

    @Transactional
    public void logoutBearer(String bearerHeader) {
        if (bearerHeader == null) return;
        String token = bearerHeader.startsWith("Bearer ")
                ? bearerHeader.substring(7).trim()
                : bearerHeader.trim();
        if (token.isBlank()) return;
        authTokenRepository.deleteByToken(token);
    }
}
