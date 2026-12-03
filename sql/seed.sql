-- ClientNest CRM - seed (test) data. Run after schema.sql.
-- Logins (choose the role on the login screen, then ID / password):
--   Administrator: admin / admin123   (set in db.properties)
--   Employees:  1 / liwei123   2 / aziza123   3 / chenjie123   4 / bobur123
--   Customers:  1 / zhang123   2 / dilnoza123   3 / wang123   4 / jasur123   5 / liu123   6 / malika123
USE clientnest_crm;

INSERT INTO product (product_id, product_name, production_date, product_type, price) VALUES
(1, 'CRM Standard License', '2026-01-15', 'Software', 2400.00),
(2, 'CRM Pro License',      '2026-03-01', 'Software', 4800.00),
(3, 'Cloud Storage 1TB',    '2026-02-10', 'Service',   600.00),
(4, 'Barcode Scanner X2',   '2025-11-20', 'Hardware',  350.00),
(5, 'Receipt Printer P58',  '2025-12-05', 'Hardware',  420.00),
(6, 'Annual Support Plan',  '2026-01-01', 'Service',   900.00);

INSERT INTO employee (employee_id, name, department, product_id, task_plan_id, salary, employee_type, password_hash) VALUES
(1, 'Li Wei', 'Sales', 1, NULL, 8500.00, 'SALES', 'pbkdf2$120000$uFzbo3cUuHA6EFsf6inSkA==$97mLWA7fplBLL7HIZenufboornqo6INkneG3+Gw2hpM='),
(2, 'Aziza Karimova', 'Sales', 2, NULL, 9000.00, 'SALES', 'pbkdf2$120000$5DpNeHca+HaMZw5O+pCwRg==$EpYsohMr3WX2+gGp0GhqTc4bDF3jPQ0EJzVnTN3hJa8='),
(3, 'Chen Jie', 'Customer Service', 6, NULL, 7000.00, 'SERVICE', 'pbkdf2$120000$xa23WQ4cOOaHoaALqWq3Rg==$QT8KxLBDyTzjsYFtBEcYv7/ZYlVSpCRv5bi6SSfEGEA='),
(4, 'Bobur Aliyev', 'Sales', 4, NULL, 8200.00, 'SALES', 'pbkdf2$120000$CMtsbWNuCdnyxaXbqmDO8g==$lJknbhO4BPZIt7L1QvA+dSapl6XYK9iaAA0Nk3f2OHM=');

INSERT INTO task_plan (employee_id, customer_name, planned_profit, planned_time, completed_as_planned, implementation) VALUES
(1, 'Zhang Min', 1200.00, '2026-09-15', 1, 'DONE'),
(1, 'Wang Fang', 1500.00, '2026-10-20', 0, 'DONE'),
(1, 'Wang Fang', 800.00, '2026-12-20', 0, 'IN_PROGRESS'),
(2, 'Dilnoza Tosheva', 2000.00, '2026-08-01', 1, 'DONE'),
(2, 'Liu Yang', 3500.00, '2026-10-15', 1, 'DONE'),
(2, 'Liu Yang', 1000.00, '2026-12-28', 0, 'NOT_STARTED'),
(3, 'Malika Nazarova', 400.00, '2026-11-30', 1, 'DONE'),
(3, 'Zhang Min', 300.00, '2026-12-18', 0, 'IN_PROGRESS'),
(4, 'Jasur Rahimov', 1300.00, '2026-10-05', 1, 'DONE'),
(4, 'Jasur Rahimov', 900.00, '2026-12-25', 0, 'NOT_STARTED');

-- each employee's current work plan
UPDATE employee SET task_plan_id = 3 WHERE employee_id = 1;
UPDATE employee SET task_plan_id = 6 WHERE employee_id = 2;
UPDATE employee SET task_plan_id = 8 WHERE employee_id = 3;
UPDATE employee SET task_plan_id = 10 WHERE employee_id = 4;

INSERT INTO customer (customer_id, name, contact, address, credit, product_ids, consumption_time, owner_employee_id, password_hash, consumption_amount) VALUES
(1, 'Zhang Min', '+8613800000001', 'Nanjing, Pukou District, 12 Jiangpu Rd', 'A', '1,4,6', '2026-09-12 14:00:00', 1, 'pbkdf2$120000$OaUxS9/Lc4lsNan0EUrOYw==$bc0ZeosIYJczrswctQXur4fH8bIMvoYXvA88rFR6fu4=', 4350.00),
(2, 'Dilnoza Tosheva', '+998901112233', 'Tashkent, Chilonzor 9-15', 'B', '2,3', '2026-07-21 11:35:00', 2, 'pbkdf2$120000$qO40DUvFKZ5P2eCkE+QEZA==$JaGV6NMTYHaU6Abu6Gp+gHmxaHZx8pAn/hZEK25VTqs=', 6000.00),
(3, 'Wang Fang', '+8613800000003', 'Nanjing, Gulou District, 88 Zhongshan Rd', 'B', '1,5', '2026-08-02 09:45:00', 1, 'pbkdf2$120000$PKblCGihIaB3fZHF3UJ8fQ==$YJr2iAFt/ri7C0Q6/SwBEHxyllO9hrpUyl/Lh0zTW+g=', 5640.00),
(4, 'Jasur Rahimov', '+998935554466', 'Samarkand, Registon St 4', 'C', '4,5', '2026-09-30 16:12:00', 4, 'pbkdf2$120000$S+GAEb2erEathj/vzt1Npg==$IxpysUSA3vlHvZQnYzIQ1rWiyBYXWZyv61RTER8/GZQ=', 3850.00),
(5, 'Liu Yang', 'liuyang@example.com', 'Shanghai, Pudong, 200 Century Ave', 'A', '2,6,3', '2026-11-14 15:20:00', 2, 'pbkdf2$120000$8yhacO0zy9sW5RSayb+cCQ==$IIIZrKhSNGvhVXt9oK3+wfFlNxvcxrTfXWYC09le/Z0=', 12000.00),
(6, 'Malika Nazarova', '+998977778899', 'Bukhara, Navoi St 21', 'D', '6,4', '2026-11-02 10:02:00', 3, 'pbkdf2$120000$crXFJg36GC6QZ+wRgW3Q6Q==$1Eydgpz3tEjxJ6q0e4dklr08sydCSE91N/ltt/8sKW4=', 1250.00);

INSERT INTO feedback (submitter, feedback_time, content, product_id, status) VALUES
('Zhang Min',       '2026-06-20 09:00:00', 'Scanner setup was fast, thank you.', 4, 'RESOLVED'),
('Dilnoza Tosheva', '2026-08-05 18:30:00', 'Please add Uzbek language to the reports.', 2, 'PENDING'),
('Malika Nazarova', '2026-11-10 12:15:00', 'Support answered my call late.', 6, 'PENDING');
