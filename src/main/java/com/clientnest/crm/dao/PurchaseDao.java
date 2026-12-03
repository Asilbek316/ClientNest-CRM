package com.clientnest.crm.dao;

import com.clientnest.crm.model.Purchase;
import java.util.List;

public interface PurchaseDao {
    List<Purchase> findByCustomer(int customerId);
}
