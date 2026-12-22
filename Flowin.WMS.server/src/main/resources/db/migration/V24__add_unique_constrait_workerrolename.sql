alter table worker_roles
add constraint unq_worker_role_name  unique (worker_role_name);