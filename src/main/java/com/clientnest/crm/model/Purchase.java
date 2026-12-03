package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One product bought by a customer, with its consumption (purchase) time. */
public class Purchase {
    private int purchaseId;
    private int customerId;
    private String customerName;
    private int productId;
    private String productName;
    private String productType;
    private int quantity;
    private BigDecimal amount;
    private LocalDateTime consumptionTime;

    public int getPurchaseId() { return purchaseId; }
    public void setPurchaseId(int purchaseId) { this.purchaseId = purchaseId; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getConsumptionTime() { return consumptionTime; }
    public void setConsumptionTime(LocalDateTime consumptionTime) { this.consumptionTime = consumptionTime; }
}
