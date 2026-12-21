package com.flowin.wms.department;

import com.flowin.wms.warehouse.Warehouse;
import com.flowin.wms.workarea.WorkArea;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "departments")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Min(value = 1)
    Integer departmentId;

    @NotNull
    @Min(value = 1)
    @JoinColumn(name = "wh_id")
    @ManyToOne(fetch = FetchType.LAZY)
    Warehouse warehouse;

    @NotNull
    @JoinColumn(name = "responsibility_area_id")
    // optional = true - (default value) - related entity hasn't to be
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    WorkArea responsibilityArea;

    @NotNull
    @NotBlank
    @Column(length = 100)
    String departmentName;


    public Department() {}

    public Department(Warehouse wh, WorkArea respArea, String name)
    {
        warehouse = wh;
        responsibilityArea = respArea;
        departmentName = name;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public WorkArea getResponsibilityArea() {
        return responsibilityArea;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public Boolean getIsActive()
    {
        return responsibilityArea.getIsActive();
    }

    public Boolean deactivateDepartment()
    {
        this.responsibilityArea.deactivateWorkArea();
        return true;
    }
}
