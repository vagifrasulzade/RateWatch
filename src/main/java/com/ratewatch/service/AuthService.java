package com.ratewatch.service;

import com.ratewatch.domain.entity.User;
import com.ratewatch.domain.enums.Role;
import com.ratewatch.dto.request.LoginRequest;
import com.ratewatch.dto.request.RegisterRequest;
import com.ratewatch.dto.response.AuthResponse;
import com.ratewatch.exception.AuthException;
import com.ratewatch.mapper.UserMapper;
import com.ratewatch.repository.UserRepository;
import com.ratewatch.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new AuthException("Username already taken");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new AuthException("Email already registered");
        }
        User user = userMapper.toEntity(req);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(Role.USER);
        user.setEnabled(true);
        userRepository.save(user);
        return buildResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
            .orElseThrow(() -> new AuthException("Invalid credentials"));
        if (!user.getEnabled()) throw new AuthException("Account disabled");
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new AuthException("Invalid credentials");
        }
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.generate(user.getUsername(), List.of(user.getRole().name()));
        return new AuthResponse(token, "Bearer",
            jwtService.expirationSeconds(), user.getUsername(), user.getRole().name());
    }
}
