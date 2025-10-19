package com.medistore.medistore.repository;

import com.medistore.medistore.model.Inventory;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByMedicineCode(String medicineCode);
    boolean existsByMedicineCode(String medicineCode);

    // search helpers used by service
    List<Inventory> findByNameContainingIgnoreCase(String name);
    List<Inventory> findByCategoryIgnoreCase(String category);

    long countByStatus(Inventory.Status status);
    long countByExpiryDateBetween(LocalDate from, LocalDate to);
}
