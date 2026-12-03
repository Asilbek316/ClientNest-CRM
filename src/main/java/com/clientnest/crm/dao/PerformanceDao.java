package com.clientnest.crm.dao;

import com.clientnest.crm.model.EmployeePerformance;
import java.util.List;

public interface PerformanceDao {
    /** Raw performance figures for every employee (not yet ranked). */
    List<EmployeePerformance> loadAll();
}
