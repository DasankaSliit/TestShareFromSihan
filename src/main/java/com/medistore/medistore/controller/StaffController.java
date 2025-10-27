package com.medistore.medistore.controller;

import com.medistore.medistore.service.StaffService;
import com.medistore.medistore.staff.dto.StaffResponse;
import com.medistore.medistore.staff.dto.UpdateStaffRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/staff", "/api/staffs"})
public class StaffController {

    private final StaffService service;

    public StaffController(StaffService service) {
        this.service = service;
    }

    // -------- CREATE: JSON --------
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(
            path = {"", "/", "/create", "/add", "/add-staff", "/create-from-ui"},
            consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse createAnyJson(@RequestBody Map<String, Object> body) {
        return service.createFromUiMap(body);
    }

    // -------- CREATE: FORM (x-www-form-urlencoded or multipart/form-data) --------
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(
            path = {"", "/", "/create", "/add", "/add-staff", "/create-from-ui"},
            consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE })
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse createAnyForm(@RequestParam MultiValueMap<String, String> form) {
        Map<String, Object> body = new HashMap<>();
        form.forEach((k, v) -> body.put(k, (v == null || v.isEmpty()) ? null : v.get(0)));
        return service.createFromUiMap(body);
    }

    // -------- READ --------
    @GetMapping
    public List<StaffResponse> list() { return service.list(); }

    @GetMapping("/{id}")
    public StaffResponse get(@PathVariable Long id) { return service.get(id); }

    // -------- UPDATE (accept flexible body) --------
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public StaffResponse update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return service.updateFromUiMap(id, body);
    }

    // -------- STATUS PATCH --------
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public StaffResponse setStatus(@PathVariable Long id, @RequestParam String status) {
        return service.setStatus(id, status);
    }

    // -------- DELETE --------
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
