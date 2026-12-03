package com.clientnest.crm.dao;

import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.UserAccount;
import java.util.List;

public interface CustomerDao {
    /** Inserts the customer and its login account in one transaction; returns the new customer ID. */
    int insert(Customer customer, UserAccount account);
    boolean update(Customer customer);
    boolean delete(int customerId);
    Customer findById(int customerId);
    List<Customer> findAll();
    List<Customer> search(String keyword);
    boolean phoneExists(String phone, int excludeCustomerId);
}
