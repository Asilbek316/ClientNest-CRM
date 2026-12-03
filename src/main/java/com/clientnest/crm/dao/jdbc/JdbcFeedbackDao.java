package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.model.Feedback;
import com.clientnest.crm.model.FeedbackStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

public class JdbcFeedbackDao extends JdbcSupport implements FeedbackDao {
    public JdbcFeedbackDao(ConnectionFactory factory) { super(factory); }

    @Override
    public int insert(Feedback f) {
        String sql = "INSERT INTO feedback (customer_id, submitter_name, feedback_time, content, product_id, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = factory.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, f.getCustomerId(), f.getSubmitterName(), Timestamp.valueOf(f.getFeedbackTime()), f.getContent(),
                    f.getProductId(), f.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                f.setFeedbackId(keys.getInt(1));
                return f.getFeedbackId();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the feedback: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Feedback> findByCustomer(int customerId) {
        return query("SELECT f.feedback_id, f.customer_id, f.submitter_name, f.feedback_time, f.content, f.product_id, "
                + "p.product_name, f.status FROM feedback f LEFT JOIN product p ON p.product_id = f.product_id "
                + "WHERE f.customer_id = ? ORDER BY f.feedback_time DESC", JdbcFeedbackDao::map, customerId);
    }

    static Feedback map(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setFeedbackId(rs.getInt("feedback_id"));
        f.setCustomerId(nullableInt(rs, "customer_id"));
        f.setSubmitterName(rs.getString("submitter_name"));
        f.setFeedbackTime(rs.getTimestamp("feedback_time").toLocalDateTime());
        f.setContent(rs.getString("content"));
        f.setProductId(nullableInt(rs, "product_id"));
        f.setProductName(rs.getString("product_name"));
        f.setStatus(FeedbackStatus.valueOf(rs.getString("status")));
        return f;
    }
}
