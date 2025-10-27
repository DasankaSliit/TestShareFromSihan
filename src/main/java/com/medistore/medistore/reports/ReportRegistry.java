package com.medistore.medistore.reports;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class ReportRegistry {

    private final AtomicLong seq = new AtomicLong(0);
    private final Map<String, ReportFile> files = new ConcurrentHashMap<>();

    public String nextId() {
        return "rpt-" + seq.incrementAndGet();
    }

    public ReportFile register(ReportFile f) {
        files.put(f.id(), f);
        return f;
    }

    public Optional<ReportFile> find(String id) {
        return Optional.ofNullable(files.get(id));
    }

    /** newest by createdAt (used by the compatibility route) */
    public Optional<ReportFile> latest() {
        return files.values().stream().max(Comparator.comparing(ReportFile::createdAt));
    }

    /** Optional: purge very old entries if you want */
    public void purgeOlderThan(Instant cutoff) {
        files.values().removeIf(f -> f.createdAt().isBefore(cutoff));
    }
}
