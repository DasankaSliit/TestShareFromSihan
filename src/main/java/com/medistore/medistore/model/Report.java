package com.medistore.medistore.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Single entity representing both a generated report record and (optionally) a scheduled job.
 * We keep enums nested here to avoid creating new files.
 */
@Entity
public class Report {

    // ===== Enums kept here so we don't need extra files =====
    public enum ReportType { SALES, INVENTORY, MOVEMENTS, FINANCIAL }
    public enum MovementType { IN, OUT, ALL }
    public enum Grouping { DAY, MEDICINE }
    public enum ReportFormat { PDF, CSV, ZIP }
    public enum ReportStatus { QUEUED, RUNNING, SUCCESS, FAILED }
    public enum Cadence { DAILY, WEEKLY, MONTHLY }

    // ===== Identity & timestamps =====
    @Id @GeneratedValue
    private UUID id;

    private Instant createdAt = Instant.now();

    // ===== Generation settings & result =====
    @Enumerated(EnumType.STRING)
    private ReportType type;

    @Enumerated(EnumType.STRING)
    private ReportFormat format;

    @Enumerated(EnumType.STRING)
    private ReportStatus status = ReportStatus.QUEUED;

    private String filePath;
    private Long fileSize;
    private String failureReason;
    private boolean splitHint;

    // ===== Scheduling (optional) =====
    private String name;                 // schedule label
    @Enumerated(EnumType.STRING)
    private Cadence cadence;             // null for ad-hoc
    private LocalTime time;              // HH:mm
    private Integer weekday;             // 0..6 (Sun..Sat) if weekly
    private Integer monthday;            // 1..31 if monthly
    private String email;                // where to email (not implemented; placeholder)

    private boolean active = true;
    private Instant nextRunAt;
    private Instant lastRunAt;

    @Lob
    private String requestJson;

    // ===== Getters/Setters =====
    public UUID getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }

    public ReportType getType() { return type; }
    public void setType(ReportType type) { this.type = type; }

    public ReportFormat getFormat() { return format; }
    public void setFormat(ReportFormat format) { this.format = format; }

    public ReportStatus getStatus() { return status; }
    public void setStatus(ReportStatus status) { this.status = status; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public boolean isSplitHint() { return splitHint; }
    public void setSplitHint(boolean splitHint) { this.splitHint = splitHint; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Cadence getCadence() { return cadence; }
    public void setCadence(Cadence cadence) { this.cadence = cadence; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public Integer getWeekday() { return weekday; }
    public void setWeekday(Integer weekday) { this.weekday = weekday; }

    public Integer getMonthday() { return monthday; }
    public void setMonthday(Integer monthday) { this.monthday = monthday; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Instant getNextRunAt() { return nextRunAt; }
    public void setNextRunAt(Instant nextRunAt) { this.nextRunAt = nextRunAt; }

    public Instant getLastRunAt() { return lastRunAt; }
    public void setLastRunAt(Instant lastRunAt) { this.lastRunAt = lastRunAt; }

    public String getRequestJson() { return requestJson; }
    public void setRequestJson(String requestJson) { this.requestJson = requestJson; }
}
