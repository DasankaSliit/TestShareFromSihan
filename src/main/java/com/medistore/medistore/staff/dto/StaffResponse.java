package com.medistore.medistore.staff.dto;

import com.medistore.medistore.model.Role;
import com.medistore.medistore.model.Staff;

import java.time.Instant;

public class StaffResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Role role;
    private String status;
    private boolean active;
    private String taskCode;
    private Instant createdAt;

    public static StaffResponse of(Staff s) {
        StaffResponse r = new StaffResponse();
        r.id = s.getId();
        r.userId = s.getUserId();
        r.firstName = s.getFirstName();
        r.lastName = s.getLastName();
        r.email = s.getEmail();
        r.phone = s.getPhone();
        r.role = s.getRole();
        r.status = s.getStatus().name();
        r.active = s.isActive();
        r.taskCode = s.getTaskCode();
        r.createdAt = s.getCreatedAt();
        return r;
    }

    // getters only (responses are read-only)
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }
    public String getStatus() { return status; }
    public boolean isActive() { return active; }
    public String getTaskCode() { return taskCode; }
    public Instant getCreatedAt() { return createdAt; }
}
