package dev.voska.JobScheduler.controller;

import dev.voska.JobScheduler.dto.request.JobCreateRequest;
import dev.voska.JobScheduler.dto.request.JobUpdateRequest;
import dev.voska.JobScheduler.dto.response.JobResponse;
import dev.voska.JobScheduler.security.ClientApplicationPrincipal;
import dev.voska.JobScheduler.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse createJob(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                                 @Valid @RequestBody JobCreateRequest request){
        return jobService.createJob(principal.id(), request);
    }

    @GetMapping
    public List<JobResponse> getJobs(@AuthenticationPrincipal ClientApplicationPrincipal principal){
        return jobService.getJobs(principal.id());
    }

    @GetMapping("/{id}")
    public JobResponse getJob(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                              @PathVariable UUID id){
        return jobService.getJob(principal.id(), id);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateJob(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                          @PathVariable UUID id, @Valid @RequestBody JobUpdateRequest request){
        jobService.updateJob(principal.id(), id, request);
    }

    @PostMapping("/{id}/pause")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pauseJob(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                         @PathVariable UUID id){
        jobService.pauseJob(principal.id(), id);
    }

    @PostMapping("/{id}/resume")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resumeJob(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                          @PathVariable UUID id){
        jobService.resumeJob(principal.id(), id);
    }
}
