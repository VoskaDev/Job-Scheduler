package dev.voska.JobScheduler.controller;

import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.response.JobScheduleResponse;
import dev.voska.JobScheduler.security.ClientApplicationPrincipal;
import dev.voska.JobScheduler.service.JobScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/jobs/schedules")
@RequiredArgsConstructor
public class JobScheduleController {

    private final JobScheduleService jobScheduleService;

    @GetMapping("/{scheduleId}")
    public JobScheduleResponse getJobSchedule(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                                              @PathVariable UUID scheduleId){
        return jobScheduleService.getJobSchedule(principal.id(), scheduleId);
    }

    @PutMapping("/{scheduleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateJobSchedule(@AuthenticationPrincipal ClientApplicationPrincipal principal,
                                  @PathVariable UUID scheduleId, @Valid @RequestBody JobScheduleRequest request){
        jobScheduleService.updateJobSchedule(principal.id(), scheduleId, request);
    }
}
