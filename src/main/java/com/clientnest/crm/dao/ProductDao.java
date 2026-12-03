package com.clientnest.crm.dao;

import com.clientnest.crm.model.Product;
import java.util.List;

public interface ProductDao {
    List<Product> findAll();
    List<Product> search(String keyword);
    Product findById(int productId);
}
