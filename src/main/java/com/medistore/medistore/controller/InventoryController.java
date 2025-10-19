package com.medistore.medistore.controller;

import com.medistore.medistore.dto.InventoryDTO;
import com.medistore.medistore.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<InventoryDTO> list(@RequestParam(required = false) String q,
                                   @RequestParam(required = false) String category) {
        return service.list(q, category);
    }

    @GetMapping("/{id}")
    public InventoryDTO get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryDTO create(@RequestBody InventoryDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public InventoryDTO update(@PathVariable Long id, @RequestBody InventoryDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}



