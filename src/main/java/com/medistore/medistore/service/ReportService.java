package com.medistore.medistore.service;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.reports.ReportFile;
import com.medistore.medistore.reports.ReportRegistry;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportService {

    private final InventoryRepository inventoryRepository;
    private final ReportRegistry registry;

    public ReportService(InventoryRepository inventoryRepository, ReportRegistry registry) {
        this.inventoryRepository = inventoryRepository;
        this.registry = registry;
    }

    /** Direct writer used by the streaming & file endpoints */
    public Path writeInventoryCsv(List<Inventory> items) throws Exception {
        Path temp = Files.createTempFile("medistore-inventory-", ".csv");
        StringBuilder sb = new StringBuilder();

        // header
        sb.append("Code,Name,Category,Stock,Min,Expiry,Status\n");

        for (Inventory i : items) {
            String code = safe(csv(i.getMedicineCode()));
            String name = safe(csv(i.getName()));
            String category = safe(csv(i.getCategory()));
            int stock = i.getStock();
            int min = i.getMinStock();
            String expiry = i.getExpiryDate() == null ? "" : i.getExpiryDate().toString();
            String status = i.getStatus() == null ? "" : i.getStatus().name();

            sb.append(code).append(',')
                    .append(name).append(',')
                    .append(category).append(',')
                    .append(stock).append(',')
                    .append(min).append(',')
                    .append(csv(expiry)).append(',')
                    .append(csv(status)).append('\n');
        }

        Files.writeString(temp, sb.toString(), StandardCharsets.UTF_8);
        return temp;
    }

    /** Generate & register a file (used by POST /api/reports/inventory) */
    public ReportFile generateAndRegisterInventoryCsv() throws Exception {
        List<Inventory> items = inventoryRepository.findAll();
        Path path = writeInventoryCsv(items);

        String dateStr = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        String filename = "inventory-" + dateStr + ".csv";
        String id = registry.nextId();

        ReportFile rf = new ReportFile(
                id,
                filename,
                "text/csv",
                path.toAbsolutePath(),
                Instant.now(),
                Files.size(path)
        );
        return registry.register(rf);
    }

    // CSV helpers
    private static String csv(String value) {
        if (value == null) return "";
        boolean needQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String v = value.replace("\"", "\"\"");
        return needQuotes ? ("\"" + v + "\"") : v;
    }

    private static String safe(String s) { return s == null ? "" : s; }
}
