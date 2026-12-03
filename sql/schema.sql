-- ClientNest CRM - Customer Management System
-- Database script (MySQL 8.0+; also runs on MariaDB 10.4+)
-- Entities follow the training manual: Customer, Employee, Feedback, Task plan, Product.
-- Purchases (customer <-> product, with consumption time) and login accounts are separate tables
-- so that every column holds one value (3NF).

DROP DATABASE IF EXISTS clientnest_crm;
CREATE DATABASE clientnest_crm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clientnest_crm;

-- Product: product ID, product name, production date, product type, price
CREATE TABLE product (
    product_id      INT            NOT NULL AUTO_INCREMENT,
    product_name    VARCHAR(100)   NOT NULL,
    production_date DATE           NOT NULL,
    product_type    VARCHAR(50)    NOT NULL,
    price           DECIMAL(12,2)  NOT NULL,
    CONSTRAINT pk_product PRIMARY KEY (product_id),
    CONSTRAINT uq_product_name UNIQUE (product_name),
    CONSTRAINT ck_product_price CHECK (price >= 0)
) ENGINE = InnoDB;

-- Employee: employee ID, name, department, product ID, salary, employee type
-- (the employee's task plans are linked from task_plan.contact_id, one employee : many plans)
CREATE TABLE employee (
    employee_id   INT            NOT NULL AUTO_INCREMENT,
    name          VARCHAR(60)    NOT NULL,
    department    VARCHAR(60)    NOT NULL,
    product_id    INT            NULL,
    salary        DECIMAL(12,2)  NOT NULL,
    employee_type VARCHAR(20)    NOT NULL,
    CONSTRAINT pk_employee PRIMARY KEY (employee_id),
    CONSTRAINT fk_employee_product FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_employee_salary CHECK (salary >= 0),
    CONSTRAINT ck_employee_type CHECK (employee_type IN ('SALES', 'SERVICE', 'MANAGER'))
) ENGINE = InnoDB;

-- Customer: customer ID, name, contact information, address, credit rating, contact ID
-- (contact ID = the employee who looks after this customer)
CREATE TABLE customer (
    customer_id   INT           NOT NULL AUTO_INCREMENT,
    name          VARCHAR(60)   NOT NULL,
    phone         VARCHAR(20)   NOT NULL,
    email         VARCHAR(100)  NULL,
    address       VARCHAR(200)  NOT NULL,
    credit_rating CHAR(1)       NOT NULL DEFAULT 'C',
    contact_id    INT           NULL,
    CONSTRAINT pk_customer PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_phone UNIQUE (phone),
    CONSTRAINT fk_customer_contact FOREIGN KEY (contact_id) REFERENCES employee (employee_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_customer_credit CHECK (credit_rating IN ('A', 'B', 'C', 'D', 'E'))
) ENGINE = InnoDB;

-- Purchased products and consumption time of each customer
CREATE TABLE purchase (
    purchase_id      INT            NOT NULL AUTO_INCREMENT,
    customer_id      INT            NOT NULL,
    product_id       INT            NOT NULL,
    quantity         INT            NOT NULL,
    amount           DECIMAL(12,2)  NOT NULL,
    consumption_time DATETIME       NOT NULL,
    CONSTRAINT pk_purchase PRIMARY KEY (purchase_id),
    CONSTRAINT fk_purchase_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_purchase_product FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_purchase_quantity CHECK (quantity > 0),
    CONSTRAINT ck_purchase_amount CHECK (amount >= 0)
) ENGINE = InnoDB;

-- Feedback: feedback ID, submitter name, feedback time, content, product ID, resolution status
CREATE TABLE feedback (
    feedback_id    INT           NOT NULL AUTO_INCREMENT,
    customer_id    INT           NULL,
    submitter_name VARCHAR(60)   NOT NULL,
    feedback_time  DATETIME      NOT NULL,
    content        VARCHAR(500)  NOT NULL,
    product_id     INT           NULL,
    status         VARCHAR(12)   NOT NULL DEFAULT 'PENDING',
    CONSTRAINT pk_feedback PRIMARY KEY (feedback_id),
    CONSTRAINT fk_feedback_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_feedback_product FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_feedback_status CHECK (status IN ('PENDING', 'RESOLVED'))
) ENGINE = InnoDB;

-- Task plan: plan ID, contact ID, customer name, planned profit, planned time,
-- completed as planned, implementation status
CREATE TABLE task_plan (
    plan_id         INT            NOT NULL AUTO_INCREMENT,
    contact_id      INT            NOT NULL,
    customer_id     INT            NULL,
    customer_name   VARCHAR(60)    NOT NULL,
    planned_profit  DECIMAL(12,2)  NOT NULL,
    planned_time    DATE           NOT NULL,
    completed_on_plan TINYINT(1)   NOT NULL DEFAULT 0,
    status          VARCHAR(12)    NOT NULL DEFAULT 'NOT_STARTED',
    CONSTRAINT pk_task_plan PRIMARY KEY (plan_id),
    CONSTRAINT fk_plan_contact FOREIGN KEY (contact_id) REFERENCES employee (employee_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_plan_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_plan_profit CHECK (planned_profit >= 0),
    CONSTRAINT ck_plan_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'DONE')),
    CONSTRAINT ck_plan_completed CHECK (completed_on_plan IN (0, 1))
) ENGINE = InnoDB;

-- Login accounts for the three roles. Passwords are stored as salted PBKDF2 hashes.
CREATE TABLE user_account (
    username      VARCHAR(30)   NOT NULL,
    password_hash VARCHAR(200)  NOT NULL,
    role          VARCHAR(10)   NOT NULL,
    employee_id   INT           NULL,
    customer_id   INT           NULL,
    CONSTRAINT pk_user_account PRIMARY KEY (username),
    CONSTRAINT uq_account_employee UNIQUE (employee_id),
    CONSTRAINT uq_account_customer UNIQUE (customer_id),
    -- no ON DELETE/ON UPDATE actions here: MySQL does not allow them on columns used in a CHECK.
    -- The application deletes the account and the customer in one transaction.
    CONSTRAINT fk_account_employee FOREIGN KEY (employee_id) REFERENCES employee (employee_id),
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
    CONSTRAINT ck_account_role CHECK (role IN ('ADMIN', 'EMPLOYEE', 'CUSTOMER')),
    CONSTRAINT ck_account_link CHECK (
        (role = 'ADMIN'    AND employee_id IS NULL     AND customer_id IS NULL) OR
        (role = 'EMPLOYEE' AND employee_id IS NOT NULL AND customer_id IS NULL) OR
        (role = 'CUSTOMER' AND customer_id IS NOT NULL AND employee_id IS NULL))
) ENGINE = InnoDB;

CREATE INDEX ix_customer_name ON customer (name);
CREATE INDEX ix_purchase_time ON purchase (consumption_time);
CREATE INDEX ix_plan_time ON task_plan (planned_time);
