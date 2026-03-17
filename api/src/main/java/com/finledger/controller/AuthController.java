package com.finledger.controller;

import com.finledger.dto.AuthRequestDto;
import com.finledger.dto.AuthResponseDto;
import com.finledger.model.AppUser;
import com.finledger.model.enums.UserRole;
import com.finledger.repository.UserRepository;
import com.finledger.service.AuditService;
import com.finledger.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User registration and login")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          AuditService auditService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody AuthRequestDto request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists: " + request.username());
        }

        AppUser user = new AppUser(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.username(),
                UserRole.VIEWER
        );
        userRepository.save(user);

        String token = jwtService.generateToken(user);

        auditService.log(user.getUsername(), "REGISTER", "AppUser", user.getId(),
                "New user registered: " + user.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponseDto(token, user.getUsername(), user.getRole().name()));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT token")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthRequestDto request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        AppUser user = (AppUser) auth.getPrincipal();
        String token = jwtService.generateToken(user);

        auditService.log(user.getUsername(), "LOGIN", "AppUser", user.getId(),
                "User logged in: " + user.getUsername());

        return ResponseEntity.ok(
                new AuthResponseDto(token, user.getUsername(), user.getRole().name()));
    }
}
