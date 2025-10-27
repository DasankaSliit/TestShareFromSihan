package com.medistore.medistore.dto;

/** Adapter for the modal: all fields come as strings and we convert them. */
public class UiRefundCreateDTO {
    private String medicineId;     // e.g. "MED001"
    private String medicineCode;   // sometimes UI may send this instead
    private String medicineName;
    private String quantity;       // "10" (string)
    private String receiptNumber;
    private String refundAmount;   // "1000" or "1,000.00" (string)
    private String status;         // "Pending (0)" etc.

    public String getMedicineId() { return medicineId; }
    public void setMedicineId(String medicineId) { this.medicineId = medicineId; }
    public String getMedicineCode() { return medicineCode; }
    public void setMedicineCode(String medicineCode) { this.medicineCode = medicineCode; }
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
