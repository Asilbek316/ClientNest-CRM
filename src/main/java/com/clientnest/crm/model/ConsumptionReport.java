package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** A customer's purchases with totals: overall amount and amount per product type. */
public class ConsumptionReport {
    private final List<Purchase> purchases;
    private final BigDecimal totalAmount;
    private final int totalQuantity;
    private final Map<String, BigDecimal> amountByType;

    public ConsumptionReport(List<Purchase> purchases, BigDecimal totalAmount, int totalQuantity, Map<String, BigDecimal> amountByType) {
        this.purchases = Collections.unmodifiableList(purchases);
        this.totalAmount = totalAmount;
        this.totalQuantity = totalQuantity;
        this.amountByType = Collections.unmodifiableMap(amountByType);
    }

    public List<Purchase> getPurchases() { return purchases; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public int getTotalQuantity() { return totalQuantity; }
    public Map<String, BigDecimal> getAmountByType() { return amountByType; }
}
