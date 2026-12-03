package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** A customer's purchased products, most recent consumption time and accumulated amount. */
public class ConsumptionReport {
    private final Customer customer;
    private final List<Product> products;
    private final Map<String, Integer> productsByType;

    public ConsumptionReport(Customer customer, List<Product> products, Map<String, Integer> productsByType) {
        this.customer = customer;
        this.products = Collections.unmodifiableList(products);
        this.productsByType = Collections.unmodifiableMap(productsByType);
    }

    public Customer getCustomer() { return customer; }
    public List<Product> getProducts() { return products; }
    /** Number of purchased products per product type (sorted by type). */
    public Map<String, Integer> getProductsByType() { return productsByType; }
    public LocalDateTime getConsumptionTime() { return customer.getConsumptionTime(); }
    public BigDecimal getConsumptionAmount() { return customer.getConsumptionAmount(); }
}
