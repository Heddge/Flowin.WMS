package com.flowin.wms.Worker;

import com.flowin.wms.department.Department;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.sql.Timestamp;

@Entity
@Table(name = "workers")
public class Worker {
    @Id
    @Column(name = "worker_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer workerId;
    @NotNull
    @Min(value = 1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    Department department;
    @NotNull
    @Min(value = 1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_role_id")
    WorkerRole role;
    @NotNull
    @NotBlank
    @Column(length = 50)
    String firstName;
    @Column(length = 50)
    String lastName;
    @NotNull
    Timestamp employedAt;
    Timestamp unemployedAt;

    public Worker() {}

    public Worker(Department dep, WorkerRole workerRole, String fName, String lastName, Timestamp emplAt, Timestamp unemplAt)
    {

    }

    public Integer getWorkerId() {
        return workerId;
    }

    public Department getDepartment() {
        return department;
    }

    public WorkerRole getRole() {
        return role;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Timestamp getEmployedAt() {
        return employedAt;
    }

    public Timestamp getUnemployedAt() {
        return unemployedAt;
    }
}
