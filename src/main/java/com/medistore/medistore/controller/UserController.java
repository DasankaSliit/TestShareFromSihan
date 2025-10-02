package com.medistore.medistore.controller;

import com.medistore.medistore.dto.UserDTO;
import com.medistore.medistore.exception.UserNotFoundException;
import com.medistore.medistore.model.User;
import com.medistore.medistore.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository repo;
    public UserController(UserRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<UserDTO> all() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(this::dto)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public UserDTO one(@PathVariable("id") Long id) {
        return repo.findById(id).map(this::dto).orElseThrow(() -> new UserNotFoundException(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO create(@Valid @RequestBody User payload) {
        if (!payload.getSetPassword().equals(payload.getConfirmPassword())) throw new IllegalArgumentException("Passwords do not match");
        try {
            User saved = repo.save(payload);
            return dto(saved);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Email already exists");
        }
    }

    @PutMapping("/{id}")
    public UserDTO update(@PathVariable("id") Long id, @Valid @RequestBody User body) {
        User u = repo.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        u.setFullName(body.getFullName());
        u.setEmailId(body.getEmailId());
        u.setCountry(body.getCountry());
        u.setMobileNo(body.getMobileNo());

        boolean hasSet = hasText(body.getSetPassword());
        boolean hasConfirm = hasText(body.getConfirmPassword());
        if (hasSet || hasConfirm) {
            if (!hasSet || !hasConfirm) throw new IllegalArgumentException("Both password fields required");
            if (!body.getSetPassword().equals(body.getConfirmPassword())) throw new IllegalArgumentException("Passwords do not match");
            u.setSetPassword(body.getSetPassword());
            u.setConfirmPassword(body.getConfirmPassword());
        }

        try {
            User saved = repo.save(u);
            return dto(saved);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Email already exists");
        }
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable("id") Long id) {
        User u = repo.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        repo.delete(u);
        return "{\"ok\":true}";
    }

    private UserDTO dto(User u) {
        return new UserDTO(u.getId(), u.getFullName(), u.getEmailId(), u.getCountry(), u.getMobileNo(), u.getCreatedAt());
    }

    private boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
