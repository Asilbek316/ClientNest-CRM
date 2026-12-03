-- ClientNest CRM - Customer Management System
-- Database script (MySQL 8.0+; also runs on MariaDB 10.4+)
-- Tables and columns follow the data structures given by the instructor (六、主要数据结构):
-- Customer, Employee, Product, TaskPlan, Feedback.

DROP DATABASE IF EXISTS clientnest_crm;
CREATE DATABASE clientnest_crm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clientnest_crm;

-- 3. Product: productId, productName, productionDate, productType, price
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

-- 2. Employee: employeeId, name, department, productId, taskPlanId, salary, employeeType, passwordHash
CREATE TABLE employee (
    employee_id   INT            NOT NULL AUTO_INCREMENT,
    name          VARCHAR(60)    NOT NULL,
    department    VARCHAR(60)    NOT NULL,
    product_id    INT            NULL,
    task_plan_id  INT            NULL,
    salary        DECIMAL(12,2)  NOT NULL,
    employee_type VARCHAR(20)    NOT NULL,
    password_hash VARCHAR(200)   NOT NULL,
    CONSTRAINT pk_employee PRIMARY KEY (employee_id),
    CONSTRAINT fk_employee_product FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_employee_salary CHECK (salary >= 0),
    CONSTRAINT ck_employee_type CHECK (employee_type IN ('SALES', 'SERVICE', 'MANAGER'))
) ENGINE = InnoDB;

-- 4. TaskPlan: planId, employeeId, customerName, plannedProfit, plannedTime, completedAsPlanned, implementation
CREATE TABLE task_plan (
    plan_id              INT            NOT NULL AUTO_INCREMENT,
    employee_id          INT            NOT NULL,
    customer_name        VARCHAR(60)    NOT NULL,
    planned_profit       DECIMAL(12,2)  NOT NULL,
    planned_time         DATE           NOT NULL,
    completed_as_planned TINYINT(1)     NOT NULL DEFAULT 0,
    implementation       VARCHAR(12)    NOT NULL DEFAULT 'NOT_STARTED',
    CONSTRAINT pk_task_plan PRIMARY KEY (plan_id),
    CONSTRAINT fk_plan_employee FOREIGN KEY (employee_id) REFERENCES employee (employee_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_plan_profit CHECK (planned_profit >= 0),
    CONSTRAINT ck_plan_completed CHECK (completed_as_planned IN (0, 1)),
    CONSTRAINT ck_plan_implementation CHECK (implementation IN ('NOT_STARTED', 'IN_PROGRESS', 'DONE'))
) ENGINE = InnoDB;

-- employee.task_plan_id -> the employee's current work plan (added after task_plan exists)
ALTER TABLE employee ADD CONSTRAINT fk_employee_plan FOREIGN KEY (task_plan_id)
    REFERENCES task_plan (plan_id) ON UPDATE CASCADE ON DELETE SET NULL;

-- 1. Customer: customerId, name, contact, address, credit, productIds, consumptionTime,
--    ownerEmployeeId, passwordHash, consumptionAmount
CREATE TABLE customer (
    customer_id        INT            NOT NULL AUTO_INCREMENT,
    name               VARCHAR(60)    NOT NULL,
    contact            VARCHAR(100)   NOT NULL,
    address            VARCHAR(200)   NOT NULL,
    credit             CHAR(1)        NOT NULL DEFAULT 'C',
    product_ids        VARCHAR(500)   NOT NULL DEFAULT '',
    consumption_time   DATETIME       NULL,
    owner_employee_id  INT            NULL,
    password_hash      VARCHAR(200)   NOT NULL,
    consumption_amount DECIMAL(12,2)  NOT NULL DEFAULT 0,
    CONSTRAINT pk_customer PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_contact UNIQUE (contact),
    CONSTRAINT fk_customer_owner FOREIGN KEY (owner_employee_id) REFERENCES employee (employee_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_customer_credit CHECK (credit IN ('A', 'B', 'C', 'D', 'E')),
    CONSTRAINT ck_customer_amount CHECK (consumption_amount >= 0)
) ENGINE = InnoDB;

-- 5. Feedback: feedbackId, submitter, feedbackTime, content, productId, status
CREATE TABLE feedback (
    feedback_id   INT           NOT NULL AUTO_INCREMENT,
    submitter     VARCHAR(60)   NOT NULL,
    feedback_time DATETIME      NOT NULL,
    content       VARCHAR(500)  NOT NULL,
    product_id    INT           NULL,
    status        VARCHAR(12)   NOT NULL DEFAULT 'PENDING',
    CONSTRAINT pk_feedback PRIMARY KEY (feedback_id),
    CONSTRAINT fk_feedback_product FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_feedback_status CHECK (status IN ('PENDING', 'RESOLVED'))
) ENGINE = InnoDB;

CREATE INDEX ix_customer_name ON customer (name);
CREATE INDEX ix_plan_time ON task_plan (planned_time);
