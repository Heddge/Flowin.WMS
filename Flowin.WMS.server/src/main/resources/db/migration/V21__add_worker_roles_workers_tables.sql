CREATE TABLE worker_roles(
    worker_role_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY CHECK (worker_role_id > 0),
    worker_role_name VARCHAR(100) NOT NULL
);

CREATE TABLE workers(
    worker_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY CHECK (worker_id > 0),
    department_id INTEGER NOT NULL REFERENCES departments(department_id),
    worker_role_id INTEGER NOT NULL REFERENCES worker_roles(worker_role_id),
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    employed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    unemployed_at TIMESTAMP WITH TIME ZONE NULL
);