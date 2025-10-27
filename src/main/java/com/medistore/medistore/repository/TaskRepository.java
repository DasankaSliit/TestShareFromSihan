package com.medistore.medistore.repository;

import com.medistore.medistore.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByEnabledTrue();
    List<Task> findByCodeIn(Collection<String> codes);
    Optional<Task> findByCode(String code);
}
