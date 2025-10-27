package com.medistore.medistore.controller;

import com.medistore.medistore.dto.CreateRefundOrderDTO;
import com.medistore.medistore.dto.RefundOrderDTO;
import com.medistore.medistore.service.RefundOrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RefundOrderController {

    private final RefundOrderService service;

    public RefundOrderController(RefundOrderService service) {
        this.service = service;
    }

    // === create ===
    @PostMapping({
            "/refunds",               // preferred
            "/refunds/create",
            "/refund/create",         // legacy/frontend fallback
            "/refund-orders",         // optional alias
            "/orders/refunds"         // optional alias
    })
    @ResponseStatus(HttpStatus.CREATED)
    public RefundOrderDTO create(@RequestBody CreateRefundOrderDTO body) {
        return service.create(body);
    }

    // === list ===
    @GetMapping({"/refunds", "/refund-orders"})
    public List<RefundOrderDTO> list() {
        return service.list();
    }

    // === get one ===
    @GetMapping({"/refunds/{id}", "/refund-orders/{id}"})
    public RefundOrderDTO one(@PathVariable Long id) {
        return service.get(id);
    }

    // === change status (approve/reject) ===
    @PatchMapping({"/refunds/{id}/status", "/refund-orders/{id}/status"})
    public RefundOrderDTO changeStatus(@PathVariable Long id,
                                       @RequestParam String status) {
        return service.changeStatus(id, status);
    }
}
