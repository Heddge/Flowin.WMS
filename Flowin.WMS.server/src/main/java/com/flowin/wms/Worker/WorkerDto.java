package com.flowin.wms.Worker;

import com.flowin.wms.department.Department;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.sql.Timestamp;

public class WorkerDto {
    public record WorkerResponse(
            @NotNull
            @Min(value = 1)
            Integer workerId,
            @NotNull
            Department department,
            @NotNull
            WorkerRole role,
            @NotNull
            @NotBlank
            @Column(length = 50)
            String firstName,
            @NotNull
            @NotBlank
            @Column(length = 50)
            String secondName,
            @NotNull
            Timestamp employedAt,
            @NotNull
            Timestamp unemployedAt
    ){}
    public record WorkerRequest(
            @NotNull
            @Min(value = 1)
            Integer departmentId,
            @NotNull
            @Min(value = 1)
            Integer workerRoleId,
            @NotNull
            @NotBlank
            @Column(length = 50)
            String firstName,
            @NotNull
            @NotBlank
            @Column(length = 50)
            String secondName,
            @NotNull
            Timestamp employedAt,
            @NotNull
            Timestamp unemployedAt
    )    {}
}
