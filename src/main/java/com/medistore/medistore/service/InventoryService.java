package com.medistore.medistore.service;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public List<Inventory> getAll() {
        return inventoryRepository.findAll();
    }

    public Inventory getById(Long id) {
        return inventoryRepository.findById(id).orElse(null);
    }

    public Inventory create(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    public Inventory update(Long id, Inventory inventory) {
        return inventoryRepository.findById(id)
                .map(existing -> {
                    existing.setMedicineId(inventory.getMedicineId());
                    existing.setName(inventory.getName());
                    existing.setCategory(inventory.getCategory());
                    existing.setQuantity(inventory.getQuantity());
                    existing.setPrice(inventory.getPrice());
                    existing.setExpiryDate(inventory.getExpiryDate());
                    existing.setStatus(inventory.getStatus());
                    return inventoryRepository.save(existing);
                })
                .orElse(null);
    }

    public void delete(Long id) {
        inventoryRepository.deleteById(id);
    }
}
