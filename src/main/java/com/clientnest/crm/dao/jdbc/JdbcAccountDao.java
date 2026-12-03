package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.AccountDao;
import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.UserAccount;

public class JdbcAccountDao extends JdbcSupport implements AccountDao {
    public JdbcAccountDao(ConnectionFactory factory) { super(factory); }

    @Override
    public UserAccount findByUsername(String username) {
        return queryOne("SELECT username, password_hash, role, employee_id, customer_id FROM user_account WHERE username = ?",
                rs -> new UserAccount(rs.getString("username"), rs.getString("password_hash"), Role.valueOf(rs.getString("role")),
                        nullableInt(rs, "employee_id"), nullableInt(rs, "customer_id")), username);
    }

    @Override
    public boolean updatePassword(String username, String passwordHash) {
        return update("UPDATE user_account SET password_hash = ? WHERE username = ?", passwordHash, username) == 1;
    }
}
