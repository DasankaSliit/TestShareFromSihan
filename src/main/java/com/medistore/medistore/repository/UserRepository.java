package com.medistore.medistore.repository;

import com.medistore.medistore.model.Role;
import com.medistore.medistore.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmailId(String emailId);
    boolean existsByUsername(String username);
    Optional<User> findByEmailId(String emailId);
    Optional<User> findByUsername(String username);
    long countByRole(Role role);
}
