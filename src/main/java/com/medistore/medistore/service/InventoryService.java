package com.medistore.medistore.service;

import com.medistore.medistore.dto.InventoryDTO;
import com.medistore.medistore.exception.NotFoundException;
import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final InventoryRepository repo;

    @Value("${medistore_alert.expiringSoonDays:7}")
    private int expiringSoonDays;

    public InventoryService(InventoryRepository repo) {
        this.repo = repo;
    }

    // ===== mapping =====
    private InventoryDTO toDTO(Inventory e) {
        InventoryDTO d = new InventoryDTO();
        d.setId(e.getId());
        d.setMedicineCode(e.getMedicineCode());
        d.setName(e.getName());
        d.setCategory(e.getCategory());
        d.setStock(e.getStock());
        d.setMinStock(e.getMinStock());
        d.setPrice(e.getPrice());
        d.setExpiryDate(e.getExpiryDate());
        d.setStatus(e.getStatus() != null ? e.getStatus().name() : null);
        return d;
    }

    /** apply incoming DTO into entity (null = don't change; ints use ">= 0" guard) */
    private void apply(InventoryDTO dto, Inventory e) {
        if (dto.getMedicineCode() != null) e.setMedicineCode(dto.getMedicineCode());
        if (dto.getName() != null)          e.setName(dto.getName());
        if (dto.getCategory() != null)      e.setCategory(dto.getCategory());
        if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) >= 0)
            e.setPrice(dto.getPrice());
        if (dto.getExpiryDate() != null)    e.setExpiryDate(dto.getExpiryDate());
        if (dto.getMinStock() != null && dto.getMinStock() >= 0)
            e.setMinStock(dto.getMinStock());
        if (dto.getStock() != null && dto.getStock() >= 0)
            e.setStock(dto.getStock());
    }

    private void recalcAndSave(Inventory e) {
        e.recalcStatus(LocalDate.now(), expiringSoonDays);
        repo.save(e);
    }

    // ===== CRUD =====
    public List<InventoryDTO> list(String q, String category) {
        List<Inventory> base =
                (q != null && !q.isBlank()) ? repo.findByNameContainingIgnoreCase(q) :
                        (category != null && !category.isBlank()) ? repo.findByCategoryIgnoreCase(category) :
                                repo.findAll();

        LocalDate now = LocalDate.now();
        base.forEach(i -> { i.recalcStatus(now, expiringSoonDays); repo.save(i); });
        return base.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public InventoryDTO get(Long id) {
        Inventory e = repo.findById(id).orElseThrow(() -> new NotFoundException("Inventory not found"));
        return toDTO(e);
    }

    @Transactional
    public InventoryDTO create(InventoryDTO dto) {
        Inventory e = new Inventory();
        // mandatory fields on create
        e.setMedicineCode(dto.getMedicineCode());
        e.setName(dto.getName());
        e.setCategory(dto.getCategory());
        e.setPrice(dto.getPrice());
        e.setExpiryDate(dto.getExpiryDate());
        e.setMinStock(dto.getMinStock() == null ? 0 : dto.getMinStock());
        e.setStock(dto.getStock() == null ? 0 : dto.getStock());
        recalcAndSave(e);
        return toDTO(e);
    }

    @Transactional
    public InventoryDTO update(Long id, InventoryDTO dto) {
        Inventory e = repo.findById(id).orElseThrow(() -> new NotFoundException("Inventory not found"));
        apply(dto, e);
        recalcAndSave(e);
        return toDTO(e);
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Inventory not found");
        repo.deleteById(id);
    }

    // ===== used by scheduler / orders =====
    @Transactional
    public void refreshStatuses() {
        LocalDate now = LocalDate.now();
        repo.findAll().forEach(i -> { i.recalcStatus(now, expiringSoonDays); repo.save(i); });
    }
}

