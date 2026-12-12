package model;

import java.time.LocalDate;

public class Batch {
    private int       batchId;
    private int       medicineId;
    private String    medicineName;   // joined from medicine table for display
    private int       supplierId;
    private String    supplierName;   // joined from supplier table for display
    private String    batchNumber;
    private LocalDate manufactureDate;
    private LocalDate expiryDate;
    private int       quantity;
    private double    purchasePrice;

    public Batch(int batchId, int medicineId, String medicineName,
                 int supplierId, String supplierName, String batchNumber,
                 LocalDate manufactureDate, LocalDate expiryDate,
                 int quantity, double purchasePrice) {
        this.batchId         = batchId;
        this.medicineId      = medicineId;
        this.medicineName    = medicineName;
        this.supplierId      = supplierId;
        this.supplierName    = supplierName;
        this.batchNumber     = batchNumber;
        this.manufactureDate = manufactureDate;
        this.expiryDate      = expiryDate;
        this.quantity        = quantity;
        this.purchasePrice   = purchasePrice;
    }

    // Getters
    public int       getBatchId()         { return batchId; }
    public int       getMedicineId()      { return medicineId; }
    public String    getMedicineName()    { return medicineName; }
    public int       getSupplierId()      { return supplierId; }
    public String    getSupplierName()    { return supplierName; }
    public String    getBatchNumber()     { return batchNumber; }
    public LocalDate getManufactureDate() { return manufactureDate; }
    public LocalDate getExpiryDate()      { return expiryDate; }
    public int       getQuantity()        { return quantity; }
    public double    getPurchasePrice()   { return purchasePrice; }

    // Setters
    public void setQuantity(int quantity)           { this.quantity = quantity; }
    public void setPurchasePrice(double price)      { this.purchasePrice = price; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    // Utility — useful for expiry alerts in UI
    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    public boolean isExpiringSoon(int withinDays) {
        return !isExpired() && LocalDate.now().plusDays(withinDays).isAfter(expiryDate);
    }

    @Override
    public String toString() {
        return batchNumber + " | " + medicineName + " | Exp: " + expiryDate;
        // useful when Batch objects are shown in a JComboBox during sales
    }
}