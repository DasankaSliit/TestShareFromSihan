package com.medistore.medistore.controller;

import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.reports.ReportFile;
import com.medistore.medistore.reports.ReportRegistry;
import com.medistore.medistore.service.ReportService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reports;
    private final ReportRegistry registry;
    private final InventoryRepository inventoryRepository;

    public ReportController(ReportService reports, ReportRegistry registry, InventoryRepository inventoryRepository) {
        this.reports = reports;
        this.registry = registry;
        this.inventoryRepository = inventoryRepository;
    }

    /** Frontend "Generate Inventory CSV" — returns metadata + downloadUrl */
    @PostMapping("/inventory")
    public Map<String, Object> generateInventory() throws Exception {
        ReportFile rf = reports.generateAndRegisterInventoryCsv();

        Map<String, Object> body = new HashMap<>();
        body.put("id", rf.id());
        body.put("filename", rf.originalFilename());
        body.put("size", rf.size());
        body.put("createdAt", rf.createdAt().toString());
        body.put("contentType", rf.contentType());
        body.put("downloadUrl", "/api/reports/download/" + rf.id());
        return body;
    }

    /** One-shot direct CSV stream (convenient for testing & exports) */
    @GetMapping("/inventory.csv")
    public ResponseEntity<Resource> streamInventoryCsv() throws Exception {
        List<Inventory> items = inventoryRepository.findAll();
        Path file = reports.writeInventoryCsv(items);

        InputStream is = Files.newInputStream(file);
        Resource body = new InputStreamResource(is);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventory.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(body);
    }

    /** Exact download by registered id (preferred) */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadById(@PathVariable String id) throws Exception {
        ReportFile rf = registry.find(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown report id"));

        if (!Files.exists(rf.path())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Report file is no longer available");
        }

        Resource body = new FileSystemResource(rf.path());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + rf.originalFilename() + "\"")
                .contentType(MediaType.parseMediaType(rf.contentType()))
                .contentLength(Files.size(rf.path()))
                .body(body);
    }

    /**
     * Compatibility route for UIs that call /download/rpt-1 directly.
     * If rpt-{n} doesn't exist, serve the latest report instead of 404.
     */
    @GetMapping("/download/rpt-{n}")
    public ResponseEntity<Resource> downloadCompat(@PathVariable int n) throws Exception {
        String wanted = "rpt-" + n;

        var exact = registry.find(wanted);
        if (exact.isPresent()) {
            ReportFile rf = exact.get();
            if (!Files.exists(rf.path()))
                throw new ResponseStatusException(HttpStatus.GONE, "Report file is no longer available");

            Resource body = new FileSystemResource(rf.path());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + rf.originalFilename() + "\"")
                    .contentType(MediaType.parseMediaType(rf.contentType()))
                    .contentLength(Files.size(rf.path()))
                    .body(body);
        }

        ReportFile latest = registry.latest()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No reports available"));

        if (!Files.exists(latest.path()))
            throw new ResponseStatusException(HttpStatus.GONE, "Report file is no longer available");

        Resource body = new FileSystemResource(latest.path());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + latest.originalFilename() + "\"")
                .contentType(MediaType.parseMediaType(latest.contentType()))
                .contentLength(Files.size(latest.path()))
                .body(body);
    }

    /** (Optional) simple cleanup hook you can call from a scheduler */
    @DeleteMapping("/purge")
    public Map<String, Object> purge() {
        registry.purgeOlderThan(Instant.now().minusSeconds(90L * 24 * 3600)); // 90 days
        return Map.of("ok", true);
    }
}
