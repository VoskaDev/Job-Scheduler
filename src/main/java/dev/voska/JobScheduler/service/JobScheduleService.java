package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.response.JobScheduleResponse;
import dev.voska.JobScheduler.entity.JobSchedule;
import dev.voska.JobScheduler.exception.ResourceNotFoundException;
import dev.voska.JobScheduler.mapper.JobScheduleMapper;
import dev.voska.JobScheduler.repository.JobScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobScheduleService {

    private final JobScheduleRepository jobScheduleRepository;
    private final JobScheduleMapper jobScheduleMapper;

    @Transactional(readOnly = true)
    public JobScheduleResponse getJobSchedule(UUID clientApplicationId, UUID id){
        return jobScheduleMapper.toResponse(findJobSchedule(clientApplicationId, id));
    }

    @Transactional
    public void updateJobSchedule(UUID clientApplicationId, UUID id, JobScheduleRequest request){
        JobSchedule schedule = findJobSchedule(clientApplicationId, id);
        jobScheduleMapper.updateEntity(request, schedule);
    }

    private JobSchedule findJobSchedule(UUID clientApplicationId, UUID id) {
        return jobScheduleRepository.findByIdAndJobClientApplicationId(id, clientApplicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Job schedule not found " + id));
    }
}
