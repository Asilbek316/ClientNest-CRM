package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Small helper shared by the JDBC DAOs: runs prepared statements and maps rows. */
abstract class JdbcSupport {
    protected final ConnectionFactory factory;

    protected JdbcSupport(ConnectionFactory factory) { this.factory = factory; }

    /** Maps one result-set row to an object. */
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = factory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(mapper.map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database query failed: " + e.getMessage(), e);
        }
    }

    protected <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    protected int update(String sql, Object... params) {
        try (Connection c = factory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Database update failed: " + e.getMessage(), e);
        }
    }

    protected static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    /** Converts a LIKE keyword so that % and _ typed by the user are matched literally. */
    protected static String like(String keyword) {
        String k = keyword == null ? "" : keyword.trim();
        return "%" + k.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    protected static Integer nullableInt(ResultSet rs, String column) throws SQLException {
        int v = rs.getInt(column);
        return rs.wasNull() ? null : v;
    }
}
