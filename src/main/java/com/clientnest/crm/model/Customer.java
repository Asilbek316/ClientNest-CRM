package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer, as defined by the instructor's data structure:
 * customerId, name, contact, address, credit, productIds, consumptionTime,
 * ownerEmployeeId, passwordHash, consumptionAmount.
 */
public class Customer {
    private int customerId;
    private String name;
    private String contact;
    private String address;
    private char credit = 'C';
    /** Purchased product IDs, several IDs separated by commas, e.g. "1,4,6". */
    private String productIds = "";
    /** Most recent consumption (purchase) time. */
    private LocalDateTime consumptionTime;
    private Integer ownerEmployeeId;
    private String ownerName;
    private String passwordHash;
    /** Accumulated consumption amount. */
    private BigDecimal consumptionAmount = BigDecimal.ZERO;

    /** The product IDs as a list of numbers. */
    public List<Integer> productIdList() {
        List<Integer> ids = new ArrayList<>();
        if (productIds == null) return ids;
        for (String part : productIds.split(",")) {
            String p = part.trim();
            if (!p.isEmpty()) ids.add(Integer.valueOf(p));
        }
        return ids;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public char getCredit() { return credit; }
    public void setCredit(char credit) { this.credit = credit; }
    public String getProductIds() { return productIds; }
    public void setProductIds(String productIds) { this.productIds = productIds; }
    public LocalDateTime getConsumptionTime() { return consumptionTime; }
    public void setConsumptionTime(LocalDateTime consumptionTime) { this.consumptionTime = consumptionTime; }
    public Integer getOwnerEmployeeId() { return ownerEmployeeId; }
    public void setOwnerEmployeeId(Integer ownerEmployeeId) { this.ownerEmployeeId = ownerEmployeeId; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public BigDecimal getConsumptionAmount() { return consumptionAmount; }
    public void setConsumptionAmount(BigDecimal consumptionAmount) { this.consumptionAmount = consumptionAmount; }

    @Override
    public String toString() { return "#" + customerId + " " + name; }
}
