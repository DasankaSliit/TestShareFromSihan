package com.medistore.medistore.service;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.service.email.EmailSenderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final InventoryRepository inventoryRepository;
    private final EmailSenderService email;

    // Optional – may be null (we resolve it via ObjectProvider)
    private final SettingsService settingsService;

    // property fallbacks
    @Value("${medistore.alert.expiringSoonDays:7}")
    private int expiringSoonDaysProp;

    @Value("${medistore.alert.alwaysSummary:false}")
    private boolean alwaysSummaryProp;

    @Value("${medistore.alert.lowStockThreshold:0}")
    private int lowStockThresholdProp;

    // ---------- SINGLE constructor (no ambiguity) ----------
    public AlertService(InventoryRepository inventoryRepository,
                        EmailSenderService email,
                        ObjectProvider<SettingsService> settingsProvider) {
        this.inventoryRepository = inventoryRepository;
        this.email = email;
        this.settingsService = settingsProvider.getIfAvailable(); // may be null
    }

    /** Run by scheduler every minute. Safe to call manually too. */
    public void emitAlerts() {
        // Read runtime cfg (DB > properties) into temps
        int expiringSoonDaysTmp  = expiringSoonDaysProp;
        boolean alwaysSummaryTmp = alwaysSummaryProp;
        int lowStockThresholdTmp = lowStockThresholdProp;

        try {
            if (settingsService != null) {
                var cfg = settingsService.ensureOne();  // creates row with defaults if missing
                if (cfg.getExpiryWarningDays() != null)   expiringSoonDaysTmp  = cfg.getExpiryWarningDays();
                if (cfg.getAlertAlwaysSummary() != null)  alwaysSummaryTmp     = cfg.getAlertAlwaysSummary();
                if (cfg.getLowStockThreshold() != null)   lowStockThresholdTmp = cfg.getLowStockThreshold();
            }
        } catch (Throwable t) {
            log.debug("Settings not available; using property fallbacks.", t);
        }

        // FINAL copies for lambda use
        final int expiringSoonDays = expiringSoonDaysTmp;
        final boolean alwaysSummary = alwaysSummaryTmp;
        final int lowStockThreshold = lowStockThresholdTmp;

        final LocalDate today = LocalDate.now();
        final LocalDate threshold = today.plusDays(Math.max(expiringSoonDays, 0));

        List<Inventory> all = inventoryRepository.findAll();

        // Low stock: prefer entity Status if present; otherwise compute via thresholds
        List<Inventory> low = all.stream()
                .filter(i -> isLowStock(i, lowStockThreshold))
                .sorted(Comparator.comparing(Inventory::getName, nullSafeString()))
                .toList();

        // Expiring soon: today..=threshold, stock > 0
        List<Inventory> expiring = all.stream()
                .filter(i -> i.getExpiryDate() != null)
                .filter(i -> !i.getExpiryDate().isAfter(threshold))
                .filter(i -> !i.getExpiryDate().isBefore(today))
                .filter(i -> safeInt(i.getStock()) > 0)
                .sorted(Comparator.comparing(Inventory::getExpiryDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        if (!email.isEnabled()) {
            log.debug("Email disabled; low={}, expiring={}", low.size(), expiring.size());
            return;
        }

        if (alwaysSummary || !low.isEmpty()) {
            sendLowEmail(today, low);
        }
        if (alwaysSummary || !expiring.isEmpty()) {
            sendExpiringEmail(today, threshold, expiring, expiringSoonDays);
        }
    }

    private boolean isLowStock(Inventory i, int globalThreshold) {
        if (i.getStatus() == Inventory.Status.LOW_STOCK) return true;
        int stock = safeInt(i.getStock());
        int minStock = safeInt(i.getMinStock());
        int threshold = Math.max(minStock, Math.max(globalThreshold, 0));
        return threshold > 0 && stock > 0 && stock <= threshold;
    }

    private void sendLowEmail(LocalDate today, List<Inventory> items) {
        var rows = items.stream().map(i ->
                EmailSenderService.tr(
                        nullSafe(i.getMedicineCode()),
                        nullSafe(i.getName()),
                        nullSafe(i.getCategory()),
                        safeInt(i.getStock()),
                        safeInt(i.getMinStock()),
                        i.getExpiryDate() == null ? "-" : i.getExpiryDate().toString(),
                        "LOW_STOCK")
        ).toList();

        String html = rows.isEmpty()
                ? "<p>No low-stock items at " + today + ".</p>"
                : EmailSenderService.buildTableEmail("Low Stock Alert (" + today + ")",
                "Below minimum stock items", rows);
        email.sendHtml("MediStore – Low Stock (" + (rows.isEmpty() ? 0 : items.size()) + ")", html);
    }

    private void sendExpiringEmail(LocalDate today, LocalDate threshold,
                                   List<Inventory> items, int days) {
        var rows = items.stream().map(i ->
                EmailSenderService.tr(
                        nullSafe(i.getMedicineCode()),
                        nullSafe(i.getName()),
                        nullSafe(i.getCategory()),
                        safeInt(i.getStock()),
                        safeInt(i.getMinStock()),
                        i.getExpiryDate() == null ? "-" : i.getExpiryDate().toString(),
                        "EXPIRING_SOON")
        ).toList();

        String html = rows.isEmpty()
                ? "<p>No expiring items at " + today + " (≤ " + threshold + ").</p>"
                : EmailSenderService.buildTableEmail(
                "Expiring Soon (" + today + " ≤ " + threshold + ")",
                "Items reaching expiry in the next " + Math.max(days, 0) + " day(s).",
                rows);
        email.sendHtml("MediStore – Expiring Soon (" + (rows.isEmpty() ? 0 : items.size()) + ")", html);
    }

    // helpers
    private static String nullSafe(String s) { return s == null ? "-" : s; }
    private static int safeInt(Integer n) { return n == null ? 0 : n; }
    private static Comparator<String> nullSafeString() {
        return Comparator.nullsLast(String::compareToIgnoreCase);
    }
}
