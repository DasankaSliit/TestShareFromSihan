package com.medistore.medistore.staff.dto;

public class UiCreateStaffRequest {
    private String firstName;
    private String lastName;
    private String role;        // "Staff" | "Admin"
    private String email;
    private String phone;
    private String status;      // "Online" | "Offline" | "Break" | "Leave" | "Inactive"
    private boolean active;     // checkbox
    private String taskCode;    // optional: INV_CHECK | LOW_STOCK | EXPIRY_CHECK

    // getters/setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getTaskCode() { return taskCode; }
    public void setTaskCode(String taskCode) { this.taskCode = taskCode; }
}
