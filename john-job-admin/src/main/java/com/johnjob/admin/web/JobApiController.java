package com.johnjob.admin.web;

import com.johnjob.admin.service.JobDefinitionService;
import com.johnjob.admin.service.JobDispatchService;
import com.johnjob.admin.web.dto.CreateJobRequest;
import com.johnjob.admin.web.dto.JobResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobApiController {

    private final JobDefinitionService jobDefinitionService;
    private final JobDispatchService jobDispatchService;

    public JobApiController(JobDefinitionService jobDefinitionService, JobDispatchService jobDispatchService) {
        this.jobDefinitionService = jobDefinitionService;
        this.jobDispatchService = jobDispatchService;
    }

    @GetMapping
    public List<JobResponse> list() {
        return jobDefinitionService.list();
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable long id) {
        return jobDefinitionService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody CreateJobRequest request) {
        return jobDefinitionService.create(request);
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable long id, @Valid @RequestBody CreateJobRequest request) {
        return jobDefinitionService.update(id, request);
    }

    @PostMapping("/{id}/trigger")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void trigger(@PathVariable long id) {
        jobDispatchService.triggerManual(id);
    }
}
