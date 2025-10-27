package com.medistore.medistore.controller;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.service.AlertService;
import com.medistore.medistore.service.InventoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin
public class AlertController {

    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;
    private final AlertService alertService;

    @Value("${medistore.alert.expiringSoonDays:7}")
    private int expiringSoonDays;

    public AlertController(InventoryRepository inventoryRepository,
                           InventoryService inventoryService,
                           AlertService alertService) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryService = inventoryService;
        this.alertService = alertService;
    }

    /**
     * Dashboard preview for all authenticated users (Admin/Pharmacist/Staff).
     * Shows current low-stock and expiring-soon items without sending emails.
     */
    @GetMapping("/summary")
    public AlertSummaryDTO summary() {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(expiringSoonDays);

        // (Scheduler also keeps statuses fresh, but we compute here too for safety)
        List<Inventory> all = inventoryRepository.findAll();

        List<AlertItemDTO> low = all.stream()
                .filter(i -> i.getStatus() == Inventory.Status.LOW_STOCK
                        || i.getStock() <= i.getMinStock())
                .map(AlertItemDTO::from)
                .toList();

        List<AlertItemDTO> expiring = all.stream()
                .filter(i -> i.getExpiryDate() != null)
                .filter(i -> !i.getExpiryDate().isAfter(threshold)) // <= today+N
                .filter(i -> !i.getExpiryDate().isBefore(today))    // >= today
                .filter(i -> i.getStock() > 0)
                .map(AlertItemDTO::from)
                .toList();

        return new AlertSummaryDTO(today.toString(), expiringSoonDays, low, expiring);
    }

    /**
     * Manual trigger to recompute statuses and send both alert emails immediately.
     * ADMIN only.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/run")
    public Map<String, Object> runNow() {
        inventoryService.refreshStatuses();
        alertService.emitAlerts();
        return Map.of("ok", true, "message", "Alerts executed and emails sent (if any).");
    }

    // ---------- DTOs (records require Java 16+; replace with classes if needed) ----------
    public static class AlertItemDTO {
        public String medicineCode;
        public String name;
        public String category;
        public int stock;
        public int minStock;
        public String expiryDate;
        public String status;

        public static AlertItemDTO from(Inventory i) {
            AlertItemDTO d = new AlertItemDTO();
            d.medicineCode = i.getMedicineCode();
            d.name = i.getName();
            d.category = i.getCategory();
            d.stock = i.getStock();
            d.minStock = i.getMinStock();
            d.expiryDate = i.getExpiryDate() == null ? null : i.getExpiryDate().toString();
            d.status = i.getStatus() == null ? "UNKNOWN" : i.getStatus().name();
            return d;
        }
    }

    public static class AlertSummaryDTO {
        public String today;
        public int expiringSoonDays;
        public List<AlertItemDTO> lowStockItems;
        public List<AlertItemDTO> expiringSoonItems;

        public AlertSummaryDTO(String today, int expiringSoonDays,
                               List<AlertItemDTO> lowStockItems,
                               List<AlertItemDTO> expiringSoonItems) {
            this.today = today;
            this.expiringSoonDays = expiringSoonDays;
            this.lowStockItems = lowStockItems;
            this.expiringSoonItems = expiringSoonItems;
        }
    }
}
