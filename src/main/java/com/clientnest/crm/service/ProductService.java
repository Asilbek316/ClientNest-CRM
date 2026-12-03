package com.clientnest.crm.service;

import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.model.Role;
import java.util.List;

/** Product search for the administrator, and the product list a customer picks from in feedback. */
public class ProductService {
    private final ProductDao productDao;

    public ProductService(ProductDao productDao) { this.productDao = productDao; }

    public List<Product> searchProducts(Session session, String keyword) {
        session.require(Role.ADMIN);
        return keyword == null || keyword.trim().isEmpty() ? productDao.findAll() : productDao.search(keyword);
    }

    public List<Product> listProducts(Session session) {
        session.require(Role.ADMIN, Role.CUSTOMER);
        return productDao.findAll();
    }
}
