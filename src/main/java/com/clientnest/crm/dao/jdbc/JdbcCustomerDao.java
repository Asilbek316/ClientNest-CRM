package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.UserAccount;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class JdbcCustomerDao extends JdbcSupport implements CustomerDao {
    private static final String SELECT =
            "SELECT c.customer_id, c.name, c.phone, c.email, c.address, c.credit_rating, c.contact_id, e.name AS contact_name "
            + "FROM customer c LEFT JOIN employee e ON e.employee_id = c.contact_id ";

    public JdbcCustomerDao(ConnectionFactory factory) { super(factory); }

    @Override
    public int insert(Customer customer, UserAccount account) {
        String sqlCustomer = "INSERT INTO customer (name, phone, email, address, credit_rating, contact_id) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlAccount = "INSERT INTO user_account (username, password_hash, role, customer_id) VALUES (?, ?, 'CUSTOMER', ?)";
        try (Connection c = factory.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sqlCustomer, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement pa = c.prepareStatement(sqlAccount)) {
                bind(ps, customer.getName(), customer.getPhone(), customer.getEmail(), customer.getAddress(),
                        String.valueOf(customer.getCreditRating()), customer.getContactId());
                ps.executeUpdate();
                int id;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
                bind(pa, account.getUsername(), account.getPasswordHash(), id);
                pa.executeUpdate();
                c.commit();
                customer.setCustomerId(id);
                return id;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the customer: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Customer customer) {
        return update("UPDATE customer SET name = ?, phone = ?, email = ?, address = ?, credit_rating = ?, contact_id = ? WHERE customer_id = ?",
                customer.getName(), customer.getPhone(), customer.getEmail(), customer.getAddress(),
                String.valueOf(customer.getCreditRating()), customer.getContactId(), customer.getCustomerId()) == 1;
    }

    @Override
    public boolean delete(int customerId) {
        // login account first (FK without cascade), then the customer; purchases go by ON DELETE CASCADE
        try (Connection c = factory.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement pa = c.prepareStatement("DELETE FROM user_account WHERE customer_id = ?");
                 PreparedStatement pc = c.prepareStatement("DELETE FROM customer WHERE customer_id = ?")) {
                bind(pa, customerId);
                pa.executeUpdate();
                bind(pc, customerId);
                boolean deleted = pc.executeUpdate() == 1;
                c.commit();
                return deleted;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the customer: " + e.getMessage(), e);
        }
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
        return query(SELECT + "WHERE c.name LIKE ? OR c.phone LIKE ? OR c.address LIKE ? OR c.email LIKE ? "
                + "OR CAST(c.customer_id AS CHAR) = ? ORDER BY c.customer_id", JdbcCustomerDao::map, k, k, k, k, keyword.trim());
    }

    @Override
    public boolean phoneExists(String phone, int excludeCustomerId) {
        Integer n = queryOne("SELECT COUNT(*) FROM customer WHERE phone = ? AND customer_id <> ?",
                rs -> rs.getInt(1), phone, excludeCustomerId);
        return n != null && n > 0;
    }

    static Customer map(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setName(rs.getString("name"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        c.setCreditRating(rs.getString("credit_rating").charAt(0));
        c.setContactId(nullableInt(rs, "contact_id"));
        c.setContactName(rs.getString("contact_name"));
        return c;
    }
}
