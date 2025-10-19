package com.medistore.medistore.service;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.service.email.EmailSenderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AlertService {

    private final InventoryRepository inventoryRepository;
    private final EmailSenderService email;

    @Value("${medistore.alert.expiringSoonDays:7}")
    private int expiringSoonDays;

    @Value("${medistore.alert.alwaysSummary:false}")
    private boolean alwaysSummary;

    public AlertService(InventoryRepository inventoryRepository, EmailSenderService email) {
        this.inventoryRepository = inventoryRepository;
        this.email = email;
    }

    /** Called by scheduler every minute (and you can call manually via /alerts/emit). */
    public void emitAlerts() {
        LocalDate today = LocalDate.now();
        List<Inventory> all = inventoryRepository.findAll();
        all.forEach(i -> { i.recalcStatus(today, expiringSoonDays); });
        inventoryRepository.saveAll(all);

        List<Inventory> low = all.stream()
                .filter(i -> i.getStatus() == Inventory.Status.LOW_STOCK)
                .toList();

        LocalDate threshold = today.plusDays(expiringSoonDays);
        List<Inventory> expiring = all.stream()
                .filter(i -> i.getExpiryDate() != null)
                .filter(i -> i.getExpiryDate().isAfter(today) || i.getExpiryDate().isEqual(today))
                .filter(i -> !i.getExpiryDate().isAfter(threshold))
                .filter(i -> i.getStock() > 0)
                .toList();

        if (alwaysSummary || !low.isEmpty()) sendLowEmail(today, low);
        if (alwaysSummary || !expiring.isEmpty()) sendExpiringEmail(today, threshold, expiring);
    }

    private void sendLowEmail(LocalDate today, List<Inventory> items) {
        if (!email.isEnabled()) return;
        var rows = items.stream().map(i ->
                EmailSenderService.tr(
                        i.getMedicineCode(), i.getName(), i.getCategory(),
                        i.getStock(), i.getMinStock(),
                        i.getExpiryDate() == null ? "-" : i.getExpiryDate().toString(),
                        "LOW_STOCK"
                )
        ).toList();

        String html = rows.isEmpty()
                ? "<p>No low-stock items at " + today + ".</p>"
                : EmailSenderService.buildTableEmail("Low Stock Alert (" + today + ")", "Below minimum threshold.", rows);

        email.sendHtml("MediStore – Low Stock (" + (rows.isEmpty() ? 0 : items.size()) + ")", html);
    }

    private void sendExpiringEmail(LocalDate today, LocalDate threshold, List<Inventory> items) {
        if (!email.isEnabled()) return;
        var rows = items.stream().map(i ->
                EmailSenderService.tr(
                        i.getMedicineCode(), i.getName(), i.getCategory(),
                        i.getStock(), i.getMinStock(),
                        i.getExpiryDate() == null ? "-" : i.getExpiryDate().toString(),
                        "EXPIRING_SOON"
                )
        ).toList();

        String html = rows.isEmpty()
                ? "<p>No expiring items at " + today + " (≤ " + threshold + ").</p>"
                : EmailSenderService.buildTableEmail("Expiring Soon (" + today + " ≤ " + threshold + ")", "These medicines will expire on or before the threshold.", rows);

        email.sendHtml("MediStore – Expiring Soon (" + (rows.isEmpty() ? 0 : items.size()) + ")", html);
    }
}



