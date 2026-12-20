package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.response.JobExecutionResponse;
import dev.voska.JobScheduler.mapper.JobExecutionMapper;
import dev.voska.JobScheduler.repository.JobExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobExecutionService {

    private final JobExecutionRepository jobExecutionRepository;
    private final JobExecutionMapper jobExecutionMapper;

    @Transactional(readOnly = true)
    public List<JobExecutionResponse> getJobExecutions(UUID clientApplicationId, UUID jobId){
        return jobExecutionRepository.findByJobIdAndJobClientApplicationIdOrderByScheduledAtDesc(jobId, clientApplicationId).stream()
                .map(jobExecutionMapper::toResponse)
                .toList();
    }
}
