package com.flowin.wms.department;

import com.flowin.wms.warehouse.Warehouse;
import com.flowin.wms.workarea.WorkArea;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

public class DepartmentDto {
    public record DepartmentResponse(
            @NotNull
            @Min(value = 1)
            Integer departmentId,
            @NotNull
            Warehouse warehouse,
            @NotNull
            WorkArea responsibilityArea,
            @NotNull
            @NotBlank
            @Length(max = 100)
            String departmentName
    ){}
    public record DepartmentRequest(
            @NotNull
            Warehouse warehouse,
            @NotNull
            WorkArea responsibilityArea,
            @NotNull
            @NotBlank
            @Length(max = 100)
            String departmentName
    ){}
}
