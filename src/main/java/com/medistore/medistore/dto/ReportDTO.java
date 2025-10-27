package com.medistore.medistore.dto;

import jakarta.validation.constraints.NotNull;
import com.medistore.medistore.model.Report.ReportType;
import com.medistore.medistore.model.Report.MovementType;
import com.medistore.medistore.model.Report.Grouping;
import com.medistore.medistore.model.Report.ReportFormat;
import com.medistore.medistore.model.Report.Cadence;

/**
 * Single DTO for both generate and schedule operations.
 * For ad-hoc generation set the fields up to `format`.
 * For scheduling also set cadence/time and optionally weekday or monthday.
 */
public class ReportDTO {

    // === Generation ===
    @NotNull public ReportType reportType;
    public String dateFrom;     // ISO yyyy-MM-dd (free-form here)
    public String dateTo;
    public String category;
    public String medicine;
    public MovementType movementType;
    public Grouping grouping = Grouping.DAY;
    @NotNull public ReportFormat format = ReportFormat.PDF;

    // === Scheduling (optional) ===
    public Cadence cadence;     // null for one-time generate
    public String time;         // HH:mm (required if cadence != null)
    public Integer weekday;     // if weekly (0..6; Sun..Sat)
    public Integer monthday;    // if monthly (1..31)
    public String name;         // schedule label
    public String email;        // optional
}

