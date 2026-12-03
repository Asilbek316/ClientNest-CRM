package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

public class JdbcCustomerDao extends JdbcSupport implements CustomerDao {
    private static final String SELECT =
            "SELECT c.customer_id, c.name, c.contact, c.address, c.credit, c.product_ids, c.consumption_time, "
            + "c.owner_employee_id, e.name AS owner_name, c.password_hash, c.consumption_amount "
            + "FROM customer c LEFT JOIN employee e ON e.employee_id = c.owner_employee_id ";

    public JdbcCustomerDao(ConnectionFactory factory) { super(factory); }

    @Override
    public int insert(Customer c) {
        String sql = "INSERT INTO customer (name, contact, address, credit, product_ids, consumption_time, owner_employee_id, "
                + "password_hash, consumption_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = factory.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, c.getName(), c.getContact(), c.getAddress(), String.valueOf(c.getCredit()), c.getProductIds(),
                    c.getConsumptionTime() == null ? null : Timestamp.valueOf(c.getConsumptionTime()),
                    c.getOwnerEmployeeId(), c.getPasswordHash(), c.getConsumptionAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                c.setCustomerId(keys.getInt(1));
                return c.getCustomerId();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the customer: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Customer c) {
        return update("UPDATE customer SET name = ?, contact = ?, address = ?, credit = ?, product_ids = ?, consumption_time = ?, "
                + "owner_employee_id = ?, consumption_amount = ? WHERE customer_id = ?",
                c.getName(), c.getContact(), c.getAddress(), String.valueOf(c.getCredit()), c.getProductIds(),
                c.getConsumptionTime() == null ? null : Timestamp.valueOf(c.getConsumptionTime()),
                c.getOwnerEmployeeId(), c.getConsumptionAmount(), c.getCustomerId()) == 1;
    }

    @Override
    public boolean delete(int customerId) {
        return update("DELETE FROM customer WHERE customer_id = ?", customerId) == 1;
    }

    @Override
    public Customer findById(int customerId) {
        return queryOne(SELECT + "WHERE c.customer_id = ?", JdbcCustomerDao::map, customerId);
    }

    @Override
    public List<Customer> findAll() {
        return query(SELECT + "ORDER BY c.customer_id", JdbcCustomerDao::map);
    }

    @Override
    public List<Customer> search(String keyword) {
        String k = like(keyword);
        return query(SELECT + "WHERE c.name LIKE ? OR c.contact LIKE ? OR c.address LIKE ? "
                + "OR CAST(c.customer_id AS CHAR) = ? ORDER BY c.customer_id", JdbcCustomerDao::map, k, k, k, keyword.trim());
    }

    @Override
    public boolean contactExists(String contact, int excludeCustomerId) {
        Integer n = queryOne("SELECT COUNT(*) FROM customer WHERE contact = ? AND customer_id <> ?",
                rs -> rs.getInt(1), contact, excludeCustomerId);
        return n != null && n > 0;
    }

    @Override
    public boolean updatePassword(int customerId, String passwordHash) {
        return update("UPDATE customer SET password_hash = ? WHERE customer_id = ?", passwordHash, customerId) == 1;
    }

    static Customer map(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setName(rs.getString("name"));
        c.setContact(rs.getString("contact"));
        c.setAddress(rs.getString("address"));
        c.setCredit(rs.getString("credit").charAt(0));
        c.setProductIds(rs.getString("product_ids"));
        Timestamp t = rs.getTimestamp("consumption_time");
        c.setConsumptionTime(t == null ? null : t.toLocalDateTime());
        c.setOwnerEmployeeId(nullableInt(rs, "owner_employee_id"));
        c.setOwnerName(rs.getString("owner_name"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setConsumptionAmount(rs.getBigDecimal("consumption_amount"));
        return c;
    }
}
