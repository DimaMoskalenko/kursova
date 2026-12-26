CREATE TABLE IF NOT EXISTS departments (
    id SERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE IF NOT EXISTS employees (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    position VARCHAR(120) NOT NULL,
    hire_date DATE NOT NULL,
    salary NUMERIC(12, 2) NOT NULL CHECK (salary > 0),
    department_id INTEGER NOT NULL REFERENCES departments(id) ON DELETE RESTRICT
);

INSERT INTO departments (name, description) VALUES
    ('Інженерія', 'Розробка та підтримка ПЗ'),
    ('Бухгалтерія', 'Фінансовий облік та звітність'),
    ('HR', 'Управління персоналом')
ON CONFLICT (name) DO NOTHING;

INSERT INTO employees (full_name, position, hire_date, salary, department_id)
SELECT 'Коваленко Олександр Іванович', 'Java Developer', DATE '2020-03-15', 42000.00, id
FROM departments WHERE name = 'Інженерія'
ON CONFLICT DO NOTHING;

INSERT INTO employees (full_name, position, hire_date, salary, department_id)
SELECT 'Мельник Ірина Сергіївна', 'Senior Accountant', DATE '2018-09-01', 35000.00, id
FROM departments WHERE name = 'Бухгалтерія'
ON CONFLICT DO NOTHING;

INSERT INTO employees (full_name, position, hire_date, salary, department_id)
SELECT 'Бондар Тарас Петрович', 'QA Engineer', DATE '2022-06-10', 31000.00, id
FROM departments WHERE name = 'Інженерія'
ON CONFLICT DO NOTHING;
