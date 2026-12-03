package com.clientnest.crm.dao;

import com.clientnest.crm.model.Feedback;
import java.util.List;

public interface FeedbackDao {
    int insert(Feedback feedback);
    List<Feedback> findByCustomer(int customerId);
}
