package com.medistore.medistore.service;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.service.email.EmailSenderService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AlertService {

    private final InventoryRepository inventoryRepository;
    private final EmailSenderService emailSenderService;

    public AlertService(InventoryRepository inventoryRepository,
                        EmailSenderService emailSenderService) {
        this.inventoryRepository = inventoryRepository;
        this.emailSenderService = emailSenderService;
    }

    public void sendLowStockAlerts(int threshold, String recipient) {
        List<Inventory> low = inventoryRepository.findByQuantityLessThan(threshold);
        if (low.isEmpty()) return;

        StringBuilder body = new StringBuilder("Low Stock Alert:\n\n");
        for (Inventory item : low) {
            body.append(item.getName())
                    .append(" - Qty: ")
                    .append(item.getQuantity())
                    .append("\n");
        }
        emailSenderService.sendEmail(recipient, "Low Stock Alert", body.toString());
    }

    public void sendExpiryAlerts(String recipient) {
        List<Inventory> expired = inventoryRepository.findByExpiryDateBefore(LocalDate.now());
        if (expired.isEmpty()) return;

        StringBuilder body = new StringBuilder("Expired Medicines Alert:\n\n");
        for (Inventory item : expired) {
            body.append(item.getName())
                    .append(" - Expired on: ")
                    .append(item.getExpiryDate())
                    .append("\n");
        }
        emailSenderService.sendEmail(recipient, "Expired Medicines Alert", body.toString());
    }

    public void sendExpiringSoonAlerts(int days, String recipient) {
        LocalDate until = LocalDate.now().plusDays(days);
        List<Inventory> soon = inventoryRepository.findByExpiryDateBefore(until);
        if (soon.isEmpty()) return;

        StringBuilder body = new StringBuilder("Medicines Expiring Soon (within " + days + " days):\n\n");
        for (Inventory item : soon) {
            body.append(item.getName())
                    .append(" - Expiry Date: ")
                    .append(item.getExpiryDate())
                    .append("\n");
        }
        emailSenderService.sendEmail(recipient, "Medicines Expiring Soon", body.toString());
    }
}
