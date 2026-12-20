package dev.voska.JobScheduler.controller;

import dev.voska.JobScheduler.dto.response.JobExecutionResponse;
import dev.voska.JobScheduler.security.ClientApplicationPrincipal;
import dev.voska.JobScheduler.service.JobExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobExecutionController {

    private final JobExecutionService jobExecutionService;

    @GetMapping("/{jobId}/executions")
    public List<JobExecutionResponse> getJobExecutions(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                                                      @PathVariable UUID jobId){
        return jobExecutionService.getJobExecutions(principal.id(), jobId);
    }
}
