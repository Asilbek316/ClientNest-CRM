package com.clientnest.crm.dao;

import com.clientnest.crm.model.Customer;
import java.util.List;

public interface CustomerDao {
    /** Inserts the customer; returns the new customer ID. */
    int insert(Customer customer);
    boolean update(Customer customer);
    boolean delete(int customerId);
    Customer findById(int customerId);
    List<Customer> findAll();
    List<Customer> search(String keyword);
    boolean contactExists(String contact, int excludeCustomerId);
    boolean updatePassword(int customerId, String passwordHash);
}
