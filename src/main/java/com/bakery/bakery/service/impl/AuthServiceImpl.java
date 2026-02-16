package com.bakery.bakery.service.impl;

import com.bakery.bakery.dto.AuthRequest;
import com.bakery.bakery.dto.AuthResponse;
import com.bakery.bakery.dto.RegisterRequest;
import com.bakery.bakery.dto.UserResponse;
import com.bakery.bakery.entity.User;
import com.bakery.bakery.enums.Role;
import com.bakery.bakery.exception.BadRequestException;
import com.bakery.bakery.mapper.EntityMapper;
import com.bakery.bakery.repository.UserRepository;
import com.bakery.bakery.security.JwtService;
import com.bakery.bakery.service.interfaces.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .address(request.address())
                .role(Role.ROLE_USER)
                .createdAt(LocalDateTime.now())
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(new org.springframework.security.core.userdetails.User(
                saved.getEmail(), saved.getPassword(), java.util.List.of()));
        UserResponse userResponse = EntityMapper.toUserResponse(saved);
        return new AuthResponse(token, "Bearer", userResponse);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));
        String token = jwtService.generateToken(new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(), java.util.List.of()));

        return new AuthResponse(token, "Bearer", EntityMapper.toUserResponse(user));
    }
}
