// src/main/java/com/medistore/medistore/controller/AuthController.java
package com.medistore.medistore.controller;

import com.medistore.medistore.dto.AuthResponse;
import com.medistore.medistore.dto.LoginRequest;
import com.medistore.medistore.dto.RegisterRequest;
import com.medistore.medistore.model.Role;
import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.UserRepository;
import com.medistore.medistore.security.JwtService;
import com.medistore.medistore.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    // <— TOGGLE: set true to allow public admin registration
    @Value("${medistore.auth.allow-open-admin:false}")
    private boolean allowOpenAdmin;

    public AuthController(UserService userService, JwtService jwtService,
                          AuthenticationManager authenticationManager, UserRepository userRepository) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest body) {
        String login = body.getEmail() != null ? body.getEmail() : body.getUsername();
        if (login == null || body.getPassword() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing login or password");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(login, body.getPassword())
        );

        User user = userService.findByLogin(login);
        UserDetails principal = userService.asUserDetails(user);
        String jwt = jwtService.generateToken(principal);

        return ResponseEntity.ok(new AuthResponse(jwt, user.getId(), user.getFullName(),
                user.getEmailId(), user.getRole().name()));
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        if (!Objects.equals(req.getPassword(), req.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        Role desired = req.getRole() != null ? req.getRole() : Role.STAFF;

        // Bootstrap/guard: allow-open-admin=true -> skip checks; else enforce “only admin can create admins” once one exists
        if (desired == Role.ADMIN && !allowOpenAdmin && userRepository.countByRole(Role.ADMIN) > 0) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth != null && auth.isAuthenticated() &&
                    auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch("ROLE_ADMIN"::equals);
            if (!isAdmin) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only ADMIN can create another ADMIN");
            }
        }

        User saved = userService.register(req);

        // auto-login after registration
        UserDetails principal = userService.asUserDetails(saved);
        String jwt = jwtService.generateToken(principal);

        return new AuthResponse(jwt, saved.getId(), saved.getFullName(),
                saved.getEmailId(), saved.getRole().name());
    }
}
