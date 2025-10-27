package com.medistore.medistore.service;

import com.medistore.medistore.dto.CreateRefundOrderDTO;
import com.medistore.medistore.dto.RefundOrderDTO;
import com.medistore.medistore.exception.BadRequestException;
import com.medistore.medistore.exception.NotFoundException;
import com.medistore.medistore.model.Inventory;
import com.medistore.medistore.model.RefundOrder;
import com.medistore.medistore.repository.InventoryRepository;
import com.medistore.medistore.repository.RefundOrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundOrderService {

    private final RefundOrderRepository refundRepo;
    private final InventoryRepository inventoryRepo;

    // keep inventory status calculations aligned with the app
    @Value("${medistore.alert.expiringSoonDays:7}")
    private int expiringSoonDays;

    public RefundOrderService(RefundOrderRepository refundRepo,
                              InventoryRepository inventoryRepo) {
        this.refundRepo = refundRepo;
        this.inventoryRepo = inventoryRepo;
    }

    // ===================== Helpers =====================

    private String normalizeCode(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    /** removes all non A–Z/0–9, so "AMOX-500" -> "AMOX500" */
    private String compactCode(String s) {
        return s.replaceAll("[^A-Z0-9]", "");
    }

    private int parseInt(Object v, String field) {
        if (v == null) throw new BadRequestException(field + " is required");
        try {
            if (v instanceof Number n) return n.intValue();
            return Integer.parseInt(v.toString().trim());
        } catch (Exception e) {
            throw new BadRequestException(field + " must be a number");
        }
    }

    private BigDecimal parseAmount(Object v) {
        if (v == null) return BigDecimal.ZERO;
        try {
            if (v instanceof BigDecimal b) return b;
            if (v instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
            return new BigDecimal(v.toString().trim());
        } catch (Exception e) {
            throw new BadRequestException("refundAmount must be a valid number");
        }
    }

    private RefundOrder.Status parseStatus(String s) {
        if (!StringUtils.hasText(s)) return RefundOrder.Status.PENDING;
        s = s.trim().toUpperCase();
        if (s.startsWith("PENDING"))  return RefundOrder.Status.PENDING;
        if (s.startsWith("APPROVED")) return RefundOrder.Status.APPROVED;
        if (s.startsWith("REJECTED")) return RefundOrder.Status.REJECTED;
        return RefundOrder.Status.valueOf(s);
    }

    private RefundOrderDTO toDTO(RefundOrder r) {
        RefundOrderDTO d = new RefundOrderDTO();
        d.setId(r.getId());
        d.setMedicineCode(r.getMedicineCode());
        d.setMedicineName(r.getMedicineName());
        d.setQuantity(r.getQuantity());
        d.setReceiptNumber(r.getReceiptNumber());
        d.setRefundAmount(r.getRefundAmount());
        d.setStatus(r.getStatus() == null ? null : r.getStatus().name());
        d.setCreatedAt(r.getCreatedAt());
        return d;
    }

    // ===================== API =====================

    @Transactional
    public RefundOrderDTO create(CreateRefundOrderDTO in) {
        // Accept either medicineCode or medicineId (UI label may say "Medicine ID")
        final String supplied = StringUtils.hasText(in.getMedicineCode())
                ? in.getMedicineCode()
                : (StringUtils.hasText(in.getMedicineId()) ? in.getMedicineId() : null);

        if (!StringUtils.hasText(supplied)) {
            throw new BadRequestException("medicineCode/medicineId is required");
        }

        final String code     = normalizeCode(supplied);     // e.g. "AMOX-500"
        final String compact  = compactCode(code);           // -> "AMOX500"
        final int qty         = parseInt(in.getQuantity(), "quantity");
        if (qty <= 0) throw new BadRequestException("quantity must be > 0");

        final BigDecimal amount = parseAmount(in.getRefundAmount());

        // Try exact code, then compact code. Optionally fall back to name.
        Inventory inv = inventoryRepo.findByMedicineCode(code)
                .orElseGet(() -> inventoryRepo.findByMedicineCode(compact)
                        .orElseGet(() -> {
                            if (StringUtils.hasText(in.getMedicineName())) {
                                var hits = inventoryRepo.findByNameContainingIgnoreCase(in.getMedicineName().trim());
                                if (!hits.isEmpty()) return hits.get(0);
                            }
                            throw new NotFoundException("Inventory not found: " + supplied);
                        }));

        final RefundOrder.Status status = parseStatus(in.getStatus());

        RefundOrder r = new RefundOrder();
        r.setMedicineCode(inv.getMedicineCode()); // keep DB code exactly
        r.setMedicineName(StringUtils.hasText(in.getMedicineName())
                ? in.getMedicineName().trim()
                : inv.getName());
        r.setQuantity(qty);
        r.setReceiptNumber(in.getReceiptNumber());
        r.setRefundAmount(amount);
        r.setStatus(status);
        r.setCreatedAt(LocalDateTime.now());
        refundRepo.save(r);

        // Only when APPROVED do we return stock to inventory immediately
        if (status == RefundOrder.Status.APPROVED) {
            inv.setStock(inv.getStock() + qty);
            inv.recalcStatus(LocalDate.now(), expiringSoonDays);
            inventoryRepo.save(inv);
        }

        return toDTO(r);
    }

    @Transactional(readOnly = true)
    public List<RefundOrderDTO> list() {
        return refundRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public RefundOrderDTO get(Long id) {
        RefundOrder r = refundRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Refund not found"));
        return toDTO(r);
    }

    /** Approve/Reject a refund and update inventory if it becomes APPROVED. */
    @Transactional
    public RefundOrderDTO changeStatus(Long id, String newStatus) {
        RefundOrder r = refundRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Refund not found"));
        RefundOrder.Status target = parseStatus(newStatus);

        // Transition to APPROVED -> add back stock once
        if (r.getStatus() != RefundOrder.Status.APPROVED && target == RefundOrder.Status.APPROVED) {
            Inventory inv = inventoryRepo.findByMedicineCode(r.getMedicineCode())
                    .orElseThrow(() -> new NotFoundException("Inventory not found for " + r.getMedicineCode()));
            inv.setStock(inv.getStock() + r.getQuantity());
            inv.recalcStatus(LocalDate.now(), expiringSoonDays);
            inventoryRepo.save(inv);
        }

        r.setStatus(target);
        refundRepo.save(r);
        return toDTO(r);
    }
}
