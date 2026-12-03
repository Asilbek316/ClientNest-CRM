package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.PurchaseDao;
import com.clientnest.crm.model.Purchase;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcPurchaseDao extends JdbcSupport implements PurchaseDao {
    public JdbcPurchaseDao(ConnectionFactory factory) { super(factory); }

    @Override
    public List<Purchase> findByCustomer(int customerId) {
        return query("SELECT pu.purchase_id, pu.customer_id, c.name AS customer_name, pu.product_id, p.product_name, p.product_type, "
                + "pu.quantity, pu.amount, pu.consumption_time FROM purchase pu "
                + "JOIN customer c ON c.customer_id = pu.customer_id JOIN product p ON p.product_id = pu.product_id "
                + "WHERE pu.customer_id = ? ORDER BY pu.consumption_time DESC, pu.purchase_id DESC",
                JdbcPurchaseDao::map, customerId);
    }

    static Purchase map(ResultSet rs) throws SQLException {
        Purchase p = new Purchase();
        p.setPurchaseId(rs.getInt("purchase_id"));
        p.setCustomerId(rs.getInt("customer_id"));
        p.setCustomerName(rs.getString("customer_name"));
        p.setProductId(rs.getInt("product_id"));
        p.setProductName(rs.getString("product_name"));
        p.setProductType(rs.getString("product_type"));
        p.setQuantity(rs.getInt("quantity"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setConsumptionTime(rs.getTimestamp("consumption_time").toLocalDateTime());
        return p;
    }
}
