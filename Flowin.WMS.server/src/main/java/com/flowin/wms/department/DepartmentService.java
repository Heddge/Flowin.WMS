package com.flowin.wms.department;

import com.flowin.wms.exception.EntityNotFoundException;
import com.flowin.wms.exception.InvalidArgumentException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentMapper mapper;
    private final DepartmentRepository repository;

    public DepartmentService(DepartmentMapper map, DepartmentRepository repo)
    {
        mapper = map;
        repository = repo;
    }

    public List<DepartmentDto.DepartmentResponse> getDepartments()
    {
        return repository.findAll().stream().map(mapper::toDepartmentResponse).toList();
    }

    public DepartmentDto.DepartmentResponse getDepartmentById(Integer id)
    {
        if (id == null || id < 1)
            throw new InvalidArgumentException(
                    "ERROR: Department id was null or less than 1",
                    "ARGUMENT: Department id",
                    "PLACED: DepartmentService::getDepartmentById"
            );

        var response = repository.findById(id);

        if (response.isEmpty())
            throw new EntityNotFoundException(
                    "ERROR: Department with that id hadn't found",
                    String.format("ENTITY: Department with id %d", id),
                    "PLACED: DepartmentService::getDepartmentById"
            );

        return mapper.toDepartmentResponse(response.get());
    }

    
}
