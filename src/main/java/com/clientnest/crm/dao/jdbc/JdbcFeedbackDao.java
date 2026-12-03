package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.model.Feedback;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class JdbcFeedbackDao extends JdbcSupport implements FeedbackDao {
    public JdbcFeedbackDao(ConnectionFactory factory) { super(factory); }

    @Override
    public int insert(Feedback f) {
        String sql = "INSERT INTO feedback (submitter, feedback_time, content, product_id, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = factory.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, f.getSubmitter(), Timestamp.valueOf(f.getFeedbackTime()), f.getContent(), f.getProductId(), f.getStatus().name());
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
}
