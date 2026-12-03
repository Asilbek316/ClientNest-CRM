-- ClientNest CRM - seed (test) data. Run after schema.sql.
-- Login accounts (username / password):
--   admin    / admin123    (ADMIN)
--   liwei    / liwei123    aziza / aziza123    chenjie / chenjie123    bobur / bobur123   (EMPLOYEE)
--   zhangmin / zhang123    dilnoza / dilnoza123    wangfang / wang123
--   jasur    / jasur123    liuyang / liu123        malika / malika123  (CUSTOMER)
USE clientnest_crm;

INSERT INTO product (product_id, product_name, production_date, product_type, price) VALUES
(1, 'CRM Standard License', '2026-01-15', 'Software', 2400.00),
(2, 'CRM Pro License',      '2026-03-01', 'Software', 4800.00),
(3, 'Cloud Storage 1TB',    '2026-02-10', 'Service',   600.00),
(4, 'Barcode Scanner X2',   '2025-11-20', 'Hardware',  350.00),
(5, 'Receipt Printer P58',  '2025-12-05', 'Hardware',  420.00),
(6, 'Annual Support Plan',  '2026-01-01', 'Service',   900.00);

INSERT INTO employee (employee_id, name, department, product_id, salary, employee_type) VALUES
(1, 'Li Wei',         'Sales',            1, 8500.00, 'SALES'),
(2, 'Aziza Karimova', 'Sales',            2, 9000.00, 'SALES'),
(3, 'Chen Jie',       'Customer Service', 6, 7000.00, 'SERVICE'),
(4, 'Bobur Aliyev',   'Sales',            4, 8200.00, 'SALES');

INSERT INTO customer (customer_id, name, phone, email, address, credit_rating, contact_id) VALUES
(1, 'Zhang Min',       '+8613800000001', 'zhangmin@example.com', 'Nanjing, Pukou District, 12 Jiangpu Rd', 'A', 1),
(2, 'Dilnoza Tosheva', '+998901112233',  'dilnoza@example.com',  'Tashkent, Chilonzor 9-15',              'B', 2),
(3, 'Wang Fang',       '+8613800000003', NULL,                   'Nanjing, Gulou District, 88 Zhongshan Rd','B', 1),
(4, 'Jasur Rahimov',   '+998935554466',  'jasur@example.com',    'Samarkand, Registon St 4',              'C', 4),
(5, 'Liu Yang',        '+8613800000005', 'liuyang@example.com',  'Shanghai, Pudong, 200 Century Ave',     'A', 2),
(6, 'Malika Nazarova', '+998977778899',  NULL,                   'Bukhara, Navoi St 21',                  'D', 3);

INSERT INTO purchase (customer_id, product_id, quantity, amount, consumption_time) VALUES
(1, 1, 1, 2400.00, '2026-06-03 10:15:00'),
(1, 4, 3, 1050.00, '2026-06-03 10:20:00'),
(1, 6, 1,  900.00, '2026-09-12 14:00:00'),
(2, 2, 1, 4800.00, '2026-07-21 11:30:00'),
(2, 3, 2, 1200.00, '2026-07-21 11:35:00'),
(3, 1, 2, 4800.00, '2026-08-02 09:40:00'),
(3, 5, 2,  840.00, '2026-08-02 09:45:00'),
(4, 4, 5, 1750.00, '2026-09-30 16:10:00'),
(4, 5, 5, 2100.00, '2026-09-30 16:12:00'),
(5, 2, 2, 9600.00, '2026-10-08 13:05:00'),
(5, 6, 2, 1800.00, '2026-10-08 13:06:00'),
(5, 3, 1,  600.00, '2026-11-14 15:20:00'),
(6, 6, 1,  900.00, '2026-11-02 10:00:00'),
(6, 4, 1,  350.00, '2026-11-02 10:02:00');

INSERT INTO feedback (customer_id, submitter_name, feedback_time, content, product_id, status) VALUES
(1, 'Zhang Min',       '2026-06-20 09:00:00', 'Scanner setup was fast, thank you.', 4, 'RESOLVED'),
(2, 'Dilnoza Tosheva', '2026-08-05 18:30:00', 'Please add Uzbek language to the reports.', 2, 'PENDING'),
(6, 'Malika Nazarova', '2026-11-10 12:15:00', 'Support answered my call late.', 6, 'PENDING');

INSERT INTO task_plan (contact_id, customer_id, customer_name, planned_profit, planned_time, completed_on_plan, status) VALUES
(1, 1, 'Zhang Min',       1200.00, '2026-09-15', 1, 'DONE'),
(1, 3, 'Wang Fang',       1500.00, '2026-10-20', 0, 'DONE'),
(1, 3, 'Wang Fang',        800.00, '2026-12-20', 0, 'IN_PROGRESS'),
(2, 2, 'Dilnoza Tosheva', 2000.00, '2026-08-01', 1, 'DONE'),
(2, 5, 'Liu Yang',        3500.00, '2026-10-15', 1, 'DONE'),
(2, 5, 'Liu Yang',        1000.00, '2026-12-28', 0, 'NOT_STARTED'),
(3, 6, 'Malika Nazarova',  400.00, '2026-11-30', 1, 'DONE'),
(3, 1, 'Zhang Min',        300.00, '2026-12-18', 0, 'IN_PROGRESS'),
(4, 4, 'Jasur Rahimov',   1300.00, '2026-10-05', 1, 'DONE'),
(4, 4, 'Jasur Rahimov',    900.00, '2026-12-25', 0, 'NOT_STARTED');

INSERT INTO user_account (username, password_hash, role, employee_id, customer_id) VALUES
('admin', 'pbkdf2$120000$0RS+RI7jOwMY7nvbVwGmgQ==$jLtmFR8yGAVPCIBdXE6s8cLzVYM+O1cdiQUpq2nSJUw=', 'ADMIN', NULL, NULL),
('liwei', 'pbkdf2$120000$0eNOr0zbHHXIu6spJtzxSQ==$cfCLn5F72Kq8CMxXwpJ5h9wqGFCK+ploKrd0FsQMURI=', 'EMPLOYEE', 1, NULL),
('aziza', 'pbkdf2$120000$GqZzoeGm/OjvcXiYpqTNXQ==$nvVq9FGPMoWaiZrKmcl4JlxPs7H8hFbgXOa/oo/60Yw=', 'EMPLOYEE', 2, NULL),
('chenjie', 'pbkdf2$120000$EX3ODTelKBWumAgU5QiVUQ==$UjFm/AHhCMZXaQKPcbRnO9ZkLFdS5a9OXnJGNNQ/GoQ=', 'EMPLOYEE', 3, NULL),
('bobur', 'pbkdf2$120000$f40+4rqNyhKRQ4NknQAyfg==$Mb1UtkKKGu9syby7ZRxYl7VYeEU/LmE9pcZtsIaAG6A=', 'EMPLOYEE', 4, NULL),
('zhangmin', 'pbkdf2$120000$awLw+dydxvTin27YXei7Cg==$hLgCECQg3DhhqP3TxI1VwhDTcgkEUx/xgTEwTEh8SSk=', 'CUSTOMER', NULL, 1),
('dilnoza', 'pbkdf2$120000$ahCOMVzdYFNoZwiYIwz+Kw==$mz1BEtSLiyqSX040J0trK2ZavwimSMzlTAy0WXCC9a8=', 'CUSTOMER', NULL, 2),
('wangfang', 'pbkdf2$120000$LpqP2EKszpGF1RQMeeIHVA==$eyf2TCkSaELu09XTr4qa4f5RveX76IuEzf0M9tCD7Gc=', 'CUSTOMER', NULL, 3),
('jasur', 'pbkdf2$120000$9s/GcRTKRWJXm5Ts5n+m2A==$RhLgJ85CWmRiOCwCh1SD4Uv+aoBp5Tj5ICFQhmPxRVE=', 'CUSTOMER', NULL, 4),
('liuyang', 'pbkdf2$120000$aTIzkMAizpg1iuKtgWJVog==$XiF3T29MCiKIxF1VeznEYdi2Ro0GGXZKWf+GLYVW1wo=', 'CUSTOMER', NULL, 5),
('malika', 'pbkdf2$120000$WmsWFjgM9VUaFV9cRoWLNw==$TrwgLBavC4Up1UFdXPTSfeHgLr3WS1LGfZn5mSz0t0Q=', 'CUSTOMER', NULL, 6);
