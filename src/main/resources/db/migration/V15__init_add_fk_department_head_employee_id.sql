ALTER TABLE departments
ADD CONSTRAINT fk_department_head FOREIGN KEY (head_employee_id) REFERENCES employees (id) ON DELETE SET NULL;