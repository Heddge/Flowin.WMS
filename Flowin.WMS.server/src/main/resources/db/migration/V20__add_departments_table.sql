CREATE TABLE departments(
    department_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY CHECK (department_id > 0),
    wh_id INTEGER NOT NULL REFERENCES warehouses(wh_id),
    responsibility_area_id INTEGER NOT NULL REFERENCES work_areas(work_area_id),
    name VARCHAR(100) NOT NULL
);