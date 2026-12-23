package com.flowin.wms.Worker;

import org.springframework.stereotype.Component;

@Component
public class WorkerMapper {
    public WorkerDto.WorkerResponse toWorkerResponse(Worker worker)
    {
        return new WorkerDto.WorkerResponse(worker.workerId, worker.department, worker.role, worker.firstName, worker.lastName, worker.employedAt, worker.unemployedAt);
    }
}
