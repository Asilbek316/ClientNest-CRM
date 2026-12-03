package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A product the company sells. */
public class Product {
    private int productId;
    private String productName;
    private LocalDate productionDate;
    private String productType;
    private BigDecimal price;

    public Product() { }

    public Product(int productId, String productName, LocalDate productionDate, String productType, BigDecimal price) {
        this.productId = productId;
        this.productName = productName;
        this.productionDate = productionDate;
        this.productType = productType;
        this.price = price;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public LocalDate getProductionDate() { return productionDate; }
    public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public String toString() { return productName + " (" + productType + ", " + price + ")"; }
}
