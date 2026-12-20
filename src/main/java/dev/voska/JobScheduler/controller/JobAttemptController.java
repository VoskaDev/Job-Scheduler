package dev.voska.JobScheduler.controller;

import dev.voska.JobScheduler.dto.response.JobAttemptResponse;
import dev.voska.JobScheduler.security.ClientApplicationPrincipal;
import dev.voska.JobScheduler.service.JobAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs/executions")
@RequiredArgsConstructor
public class JobAttemptController {

    private final JobAttemptService jobAttemptService;

    @GetMapping("/{executionId}/attempts")
    public List<JobAttemptResponse> getJobAttempts(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                                                  @PathVariable UUID executionId){
        return jobAttemptService.getJobAttempts(principal.id(), executionId);
    }
}
