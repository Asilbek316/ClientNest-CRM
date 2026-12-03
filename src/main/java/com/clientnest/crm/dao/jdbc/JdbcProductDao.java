package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.model.Product;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcProductDao extends JdbcSupport implements ProductDao {
    private static final String COLUMNS = "SELECT product_id, product_name, production_date, product_type, price FROM product ";

    public JdbcProductDao(ConnectionFactory factory) { super(factory); }

    @Override
    public List<Product> findAll() {
        return query(COLUMNS + "ORDER BY product_id", JdbcProductDao::map);
    }

    @Override
    public List<Product> search(String keyword) {
        String k = like(keyword);
        return query(COLUMNS + "WHERE product_name LIKE ? OR product_type LIKE ? OR CAST(product_id AS CHAR) = ? ORDER BY product_id",
                JdbcProductDao::map, k, k, keyword.trim());
    }

    @Override
    public Product findById(int productId) {
        return queryOne(COLUMNS + "WHERE product_id = ?", JdbcProductDao::map, productId);
    }

    static Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("product_id"), rs.getString("product_name"),
                rs.getDate("production_date").toLocalDate(), rs.getString("product_type"), rs.getBigDecimal("price"));
    }
}
