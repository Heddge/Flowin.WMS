package com.flowin.wms.department;

import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {
    DepartmentDto.DepartmentResponse toDepartmentResponse(Department department)
    {
        return new DepartmentDto.DepartmentResponse(
                department.getDepartmentId(), department.getWarehouse(),
                department.getResponsibilityArea(), department.getDepartmentName()
        );
    }
}
