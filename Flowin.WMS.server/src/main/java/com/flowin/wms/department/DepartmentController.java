package com.flowin.wms.department;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DepartmentController {
    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    @GetMapping("/api/departments")
    public ResponseEntity<List<DepartmentDto.DepartmentResponse>> getDepartments()
    {
        return ResponseEntity.status(200).body(service.getDepartments());
    }

    @GetMapping("/api/departments/{id}")
    public ResponseEntity<DepartmentDto.DepartmentResponse> getDepartmentById(@Valid @PathVariable("id") Integer id)
    {
        return ResponseEntity.status(200).body(service.getDepartmentById(id));
    }


}
