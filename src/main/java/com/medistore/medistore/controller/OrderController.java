package com.medistore.medistore.controller;

import com.medistore.medistore.dto.OrderCreateDTO;
import com.medistore.medistore.dto.OrderDTO;
import com.medistore.medistore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDTO create(@RequestBody @Valid OrderCreateDTO dto) {
        return service.createOrder(dto);
    }

    @GetMapping
    public List<OrderDTO> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public OrderDTO get(@PathVariable Long id) {
        return service.get(id);
    }
}
