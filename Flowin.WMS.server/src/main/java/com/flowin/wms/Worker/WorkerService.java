package com.flowin.wms.Worker;

import com.flowin.wms.exception.EntityNotFoundException;
import com.flowin.wms.exception.InvalidArgumentException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkerService {
    private final WorkerRepository repository;
    private final WorkerMapper mapper;

    public WorkerService(WorkerRepository repo, WorkerMapper map)
    {
        repository = repo;
        mapper = map;
    }

    public List<WorkerDto.WorkerResponse> getWorkers()
    {
        return repository.findAll().stream().map(mapper::toWorkerResponse).toList();
    }

    public WorkerDto.WorkerResponse getWorkerById(Integer id)
    {
        if (id == null || id < 1)
            throw new InvalidArgumentException(
                    "ERROR: Argument id was null or less than 1.",
                    "ARGUMENT: id",
                    "PLACED: WorkerService::getWorkerById"
            );

        var response = repository.findById(id);

        if (response.isEmpty())
            throw new EntityNotFoundException(
                    String.format("ERROR: There isn't worker with id %d",id),
                    String.format("ENTITY: Worker with id %d", id),
                    "PLACED: ShelfService::getWorkerById."
            );

        return mapper.toWorkerResponse(response.get());
    }
}
