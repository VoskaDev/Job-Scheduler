package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.request.JobCreateRequest;
import dev.voska.JobScheduler.dto.request.JobUpdateRequest;
import dev.voska.JobScheduler.dto.response.JobResponse;
import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.exception.ResourceNotFoundException;
import dev.voska.JobScheduler.mapper.JobMapper;
import dev.voska.JobScheduler.repository.JobRepository;
import dev.voska.JobScheduler.repository.ClientApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobService {
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final ClientApplicationRepository clientApplicationRepository;

    @Transactional
    public JobResponse createJob(UUID clientApplicationId, JobCreateRequest request){
        ClientApplication application = clientApplicationRepository.findById(clientApplicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Client application not found " + clientApplicationId));
        Job job = jobMapper.toEntity(request);
        job.setClientApplication(application);
        Job saved = jobRepository.save(job);
        return jobMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public JobResponse getJob(UUID clientApplicationId, UUID id){
        return jobMapper.toResponse(findJob(clientApplicationId, id));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getJobs(UUID clientApplicationId){
        return jobRepository.findByClientApplicationId(clientApplicationId).stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    @Transactional
    public void pauseJob(UUID clientApplicationId, UUID id){
        Job job = findJob(clientApplicationId, id);
        job.setJobState(JobState.PAUSED);
    }

    @Transactional
    public void resumeJob(UUID clientApplicationId, UUID id){
        Job job = findJob(clientApplicationId, id);
        job.setJobState(JobState.ACTIVE);
    }

    @Transactional
    public void updateJob(UUID clientApplicationId, UUID id, JobUpdateRequest request) {
        Job job = findJob(clientApplicationId, id);
        jobMapper.updateEntity(request, job);
    }

    private Job findJob(UUID clientApplicationId, UUID id) {
        return jobRepository.findByIdAndClientApplicationId(id, clientApplicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found " + id));
    }

}
