package com.resumecommerce.service;

import com.resumecommerce.domain.Role;
import com.resumecommerce.domain.User;
import com.resumecommerce.dto.AuthDtos.AuthResponse;
import com.resumecommerce.dto.AuthDtos.LoginRequest;
import com.resumecommerce.dto.AuthDtos.RegisterRequest;
import com.resumecommerce.dto.AuthDtos.UserResponse;
import com.resumecommerce.exception.ConflictException;
import com.resumecommerce.repository.UserRepository;
import com.resumecommerce.security.JwtService;
import com.resumecommerce.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            CurrentUserService currentUserService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered.");
        }
        User user = userRepository.save(new User(
                email,
                passwordEncoder.encode(request.password()),
                request.fullName(),
                Role.CUSTOMER
        ));
        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, toResponse(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );
        User user = userRepository.findByEmail(request.email().toLowerCase()).orElseThrow();
        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, toResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me() {
        return toResponse(currentUserService.currentUser());
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
