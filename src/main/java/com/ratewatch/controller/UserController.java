package com.ratewatch.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ratewatch.dto.response.UserResponse;
import com.ratewatch.exception.AuthException;
import com.ratewatch.mapper.UserMapper;
import com.ratewatch.repository.UserRepository;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Users")
public class UserController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @GetMapping
    public Page<UserResponse> list(@ParameterObject Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal String username) {
        return userRepository.findByUsername(username)
            .map(userMapper::toResponse)
            .orElseThrow(() -> new AuthException("Not authenticated"));
    }
}
