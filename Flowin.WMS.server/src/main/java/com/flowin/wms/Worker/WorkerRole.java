package com.flowin.wms.Worker;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "worker_roles")
public class WorkerRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "worker_role_id")
    Integer workerRoleId;
    @NotNull
    @NotBlank
    @Column(name = "worker_role_name")
    String workerRoleName;

    public WorkerRole(String roleName)
    {
        workerRoleName = roleName;
    }

    public Integer getWorkerRoleId() {
        return workerRoleId;
    }

    public String getWorkerRoleName() {
        return workerRoleName;
    }
}
