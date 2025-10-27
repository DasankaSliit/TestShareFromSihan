package com.medistore.medistore.dto;

/**
 * Accepts multiple naming styles coming from different UIs:
 * - medicineCode OR medicineId
 * - quantity/amount as strings (we'll parse safely)
 * - status can be "PENDING" or labels like "Pending (0)"
 */
public class CreateRefundOrderDTO {
    private String medicineCode;   // e.g., MED-001
    private String medicineId;     // e.g., MED001   (UI label "Medicine ID")
    private String medicineName;
    private String quantity;       // "2", "10"
    private String receiptNumber;  // "R-001"
    private String refundAmount;   // "1000", "1000.00"
    private String status;         // "PENDING", "APPROVED", "REJECTED" or "Pending (0)" etc.

    public String getMedicineCode() { return medicineCode; }
    public void setMedicineCode(String medicineCode) { this.medicineCode = medicineCode; }

    public String getMedicineId() { return medicineId; }
    public void setMedicineId(String medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }

    public String getRefundAmount() { return refundAmount; }
    public void setRefundAmount(String refundAmount) { this.refundAmount = refundAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
