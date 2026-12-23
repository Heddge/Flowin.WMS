package com.flowin.wms.Worker;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class WorkerController {
    private final WorkerService service;

    public WorkerController(WorkerService ser)
    {
        service = ser;
    }

    @GetMapping("/api/workers")
    public ResponseEntity<List<WorkerDto.WorkerResponse>> getWorkers()
    {
        return ResponseEntity.status(200).body(service.getWorkers());
    }

    @GetMapping("/api/workers/{id}")
    public ResponseEntity<List<WorkerDto.WorkerResponse>> getWorkers(@Valid @PathVariable("id") Integer id)
    {
        return ResponseEntity.status(200).body(service.getWorkerByid(id));
    }
}
