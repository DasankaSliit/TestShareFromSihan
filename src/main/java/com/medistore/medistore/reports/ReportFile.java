package com.medistore.medistore.reports;

import java.nio.file.Path;
import java.time.Instant;

public final class ReportFile {
    private final String id;                // e.g., rpt-1
    private final String originalFilename;  // e.g., inventory-2025-10-25.csv
    private final String contentType;       // e.g., text/csv
    private final Path path;                // absolute file path
    private final Instant createdAt;        // when generated
    private final long size;                // bytes

    public ReportFile(String id, String originalFilename, String contentType, Path path, Instant createdAt, long size) {
        this.id = id;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.path = path;
        this.createdAt = createdAt;
        this.size = size;
    }

    public String id() { return id; }
    public String originalFilename() { return originalFilename; }
    public String contentType() { return contentType; }
    public Path path() { return path; }
    public Instant createdAt() { return createdAt; }
    public long size() { return size; }
}
