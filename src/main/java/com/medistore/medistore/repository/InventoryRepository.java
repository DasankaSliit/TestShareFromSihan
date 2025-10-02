package com.medistore.medistore.repository;

import com.medistore.medistore.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Inventory findByMedicineId(String medicineId);

    List<Inventory> findByQuantityLessThan(int threshold);

    List<Inventory> findByExpiryDateBefore(LocalDate date);
}
