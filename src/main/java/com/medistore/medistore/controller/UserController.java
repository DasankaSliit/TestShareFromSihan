package com.medistore.medistore.controller;

import com.medistore.medistore.dto.RegisterRequest;
import com.medistore.medistore.dto.UpdateUserRequest;
import com.medistore.medistore.dto.UserDTO;
import com.medistore.medistore.model.Role;
import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UserDTO> all() {
        return repo.findAll().stream().map(this::dto).collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public UserDTO one(@PathVariable Long id) {
        User u = repo.findById(id).orElseThrow();
        return dto(u);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public UserDTO adminCreate(@RequestBody RegisterRequest payload) {
        if (!Objects.equals(payload.getPassword(), payload.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        String email = normalizeEmail(payload.getEmailId());
        if (repo.existsByEmailId(email)) throw new RuntimeException("Email already exists");

        String username = deriveUsername(payload.getUsername(), email);
        if (StringUtils.hasText(username) && repo.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        Role role = payload.getRole() != null ? payload.getRole() : Role.STAFF;

        User u = new User();
        u.setUsername(username);
        u.setFullName(payload.getFullName());
        u.setEmailId(email);
        u.setCountry(payload.getCountry());
        u.setMobileNo(payload.getMobileNo());
        u.setPassword(passwordEncoder.encode(payload.getPassword()));
        u.setRole(role);

        return dto(repo.save(u));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public UserDTO update(@PathVariable Long id, @RequestBody UpdateUserRequest body) {
        User u = repo.findById(id).orElseThrow();

        if (hasText(body.getFullName()))  u.setFullName(body.getFullName());
        if (hasText(body.getCountry()))   u.setCountry(body.getCountry());
        if (hasText(body.getMobileNo()))  u.setMobileNo(body.getMobileNo());

        if (hasText(body.getPassword())) {
            if (!Objects.equals(body.getPassword(), body.getConfirmPassword())) {
                throw new RuntimeException("Passwords do not match");
            }
            u.setPassword(passwordEncoder.encode(body.getPassword()));
        }

        return dto(repo.save(u));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        User u = repo.findById(id).orElseThrow();
        repo.delete(u);
    }

    // helpers
    private boolean hasText(String s) { return StringUtils.hasText(s); }
    private String normalizeEmail(String email) { return email == null ? null : email.trim().toLowerCase(); }
    private String deriveUsername(String requestedUsername, String email) {
        if (StringUtils.hasText(requestedUsername)) return requestedUsername.trim();
        if (!StringUtils.hasText(email)) return null;
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }
    private UserDTO dto(User u) {
        return new UserDTO(u.getId(), u.getFullName(), u.getEmailId(), u.getCountry(), u.getMobileNo(), u.getCreatedAt());
    }
}
