package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.response.JobAttemptResponse;
import dev.voska.JobScheduler.mapper.JobAttemptMapper;
import dev.voska.JobScheduler.repository.JobAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobAttemptService {

    private final JobAttemptRepository jobAttemptRepository;
    private final JobAttemptMapper jobAttemptMapper;

    @Transactional(readOnly = true)
    public List<JobAttemptResponse> getJobAttempts(UUID clientApplicationId, UUID jobExecutionId){
        return jobAttemptRepository.findByJobExecutionIdAndJobExecutionJobClientApplicationIdOrderByAttemptNumberAsc(jobExecutionId, clientApplicationId).stream()
                .map(jobAttemptMapper::toResponse)
                .toList();
    }
}
