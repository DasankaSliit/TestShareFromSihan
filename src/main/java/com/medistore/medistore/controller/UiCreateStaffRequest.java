package com.medistore.medistore.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Matches the fields in the "Add Staff Member" modal. */
public class UiCreateStaffRequest {
    @NotBlank @Size(max = 120) private String fullName;
    @NotBlank @Size(max = 40)  private String role;      // Admin | Pharmacist | Staff
    @NotBlank @Email @Size(max = 120) private String email;
    @Size(max = 30)  private String mobileNo;
    @Size(max = 20)  private String status;    // Online | Break | Off Duty
    @Size(max = 64)  private String taskCode;  // e.g., TSK001
    @Size(max = 200) private String notes;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTaskCode() { return taskCode; }
    public void setTaskCode(String taskCode) { this.taskCode = taskCode; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
