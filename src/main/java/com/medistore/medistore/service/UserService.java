package com.medistore.medistore.service;

import com.medistore.medistore.dto.RegisterRequest;
import com.medistore.medistore.model.Role;
import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public User register(RegisterRequest r) {
        String email = r.getEmailId() == null ? null : r.getEmailId().trim().toLowerCase();
        String username = (r.getUsername() != null && !r.getUsername().isBlank()) ? r.getUsername().trim()
                : (email != null ? email.substring(0, email.indexOf('@')) : null);

        if (email == null) throw new IllegalArgumentException("Email is required");
        if (repo.existsByEmailId(email)) throw new IllegalArgumentException("Email already exists");
        if (username != null && repo.existsByUsername(username)) throw new IllegalArgumentException("Username already exists");

        Role role = r.getRole() != null ? r.getRole() : Role.STAFF;

        User u = new User();
        u.setUsername(username);
        u.setFullName(r.getFullName());
        u.setEmailId(email);
        u.setCountry(r.getCountry());
        u.setMobileNo(r.getMobileNo());
        u.setPassword(encoder.encode(r.getPassword()));
        u.setRole(role);

        return repo.save(u);
    }

    public User findByLogin(String login) {
        return repo.findByEmailId(login.toLowerCase().trim())
                .or(() -> repo.findByUsername(login))
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    }

    public UserDetails asUserDetails(User u) {
        return new org.springframework.security.core.userdetails.User(
                u.getEmailId(), // principal
                u.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))
        );
    }
}
