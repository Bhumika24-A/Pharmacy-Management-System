package model;

import java.time.LocalDateTime;

public class Sale {
    private int           saleId;
    private int           customerId;
    private String        customerName;   // joined from customer table for display
    private LocalDateTime saleDate;
    private double        totalAmount;
    private String        paymentMethod;

    public Sale(int saleId, int customerId, String customerName,
                LocalDateTime saleDate, double totalAmount, String paymentMethod) {
        this.saleId        = saleId;
        this.customerId    = customerId;
        this.customerName  = customerName;
        this.saleDate      = saleDate;
        this.totalAmount   = totalAmount;
        this.paymentMethod = paymentMethod;
    }

    // Getters
    public int           getSaleId()        { return saleId; }
    public int           getCustomerId()    { return customerId; }
    public String        getCustomerName()  { return customerName; }
    public LocalDateTime getSaleDate()      { return saleDate; }
    public double        getTotalAmount()   { return totalAmount; }
    public String        getPaymentMethod() { return paymentMethod; }

    // Setters
    public void setTotalAmount(double totalAmount)     { this.totalAmount = totalAmount; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setCustomerName(String customerName)   { this.customerName = customerName; }

    @Override
    public String toString() {
        return "Sale #" + saleId + " | " + customerName + " | ₹" + totalAmount;
    }
}