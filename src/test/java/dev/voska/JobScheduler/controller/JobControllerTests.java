package dev.voska.JobScheduler.controller;

import dev.voska.JobScheduler.config.SecurityConfig;
import dev.voska.JobScheduler.dto.request.JobCreateRequest;
import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.request.JobUpdateRequest;
import dev.voska.JobScheduler.dto.response.JobResponse;
import dev.voska.JobScheduler.dto.response.JobScheduleResponse;
import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.entity.enums.ApplicationState;
import dev.voska.JobScheduler.entity.enums.HttpMethod;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.entity.enums.ScheduleType;
import dev.voska.JobScheduler.exception.ResourceNotFoundException;
import dev.voska.JobScheduler.repository.ClientApplicationRepository;
import dev.voska.JobScheduler.service.JobAttemptService;
import dev.voska.JobScheduler.service.JobExecutionService;
import dev.voska.JobScheduler.service.JobScheduleService;
import dev.voska.JobScheduler.service.JobService;
import dev.voska.JobScheduler.util.ApiKeyGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.zone.ZoneRulesException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({JobController.class, JobScheduleController.class, JobExecutionController.class, JobAttemptController.class})
@Import(SecurityConfig.class)
class JobControllerTests {

    private static final String API_KEY = "a".repeat(43);
    private static final UUID APPLICATION_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID JOB_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID SCHEDULE_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID EXECUTION_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");
    private static final String CREATE_JSON = """
            {"name":"Test job","targetUrl":"https://example.com","httpMethod":"GET","maxRetry":3,
             "schedule":{"scheduleType":"FIXED_INTERVAL","intervalSeconds":60}}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JobService jobService;
    @MockitoBean
    private JobScheduleService scheduleService;
    @MockitoBean
    private JobExecutionService executionService;
    @MockitoBean
    private JobAttemptService attemptService;
    @MockitoBean
    private ClientApplicationRepository applicationRepository;

    @BeforeEach
    void setUp() {
        ClientApplication application = mock(ClientApplication.class);
        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getName()).thenReturn("Test application");
        when(application.getApplicationState()).thenReturn(ApplicationState.ACTIVE);
        when(applicationRepository.findByApiKeyHash(ApiKeyGenerator.hashApiKey(API_KEY)))
                .thenReturn(Optional.of(application));
    }

    @Test
    void createReturns201AndResponseUsingAuthenticatedApplication() throws Exception {
        when(jobService.createJob(eq(APPLICATION_ID), any())).thenReturn(jobResponse());

        mvc.perform(auth(post("/api/jobs")).contentType(MediaType.APPLICATION_JSON).content(CREATE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(JOB_ID.toString()))
                .andExpect(jsonPath("$.jobState").value("ACTIVE"));

        verify(jobService).createJob(eq(APPLICATION_ID), argThat(request -> request.name().equals("Test job")));
    }

    @Test
    void getAndListReturn200WithResponses() throws Exception {
        when(jobService.getJob(APPLICATION_ID, JOB_ID)).thenReturn(jobResponse());
        when(jobService.getJobs(APPLICATION_ID)).thenReturn(List.of(jobResponse()));

        mvc.perform(auth(get("/api/jobs/{id}", JOB_ID)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(JOB_ID.toString()));
        mvc.perform(auth(get("/api/jobs")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(JOB_ID.toString()));
    }

    @Test
    void patchReturns204AndPassesOnlyRequestedFields() throws Exception {
        mvc.perform(auth(patch("/api/jobs/{id}", JOB_ID)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated job\"}"))
                .andExpect(status().isNoContent()).andExpect(content().string(""));

        verify(jobService).updateJob(APPLICATION_ID, JOB_ID,
                new JobUpdateRequest("Updated job", null, null, null, null));
    }

    @Test
    void pauseAndResumeReturn204AndPassPrincipalId() throws Exception {
        mvc.perform(auth(post("/api/jobs/{id}/pause", JOB_ID)))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(auth(post("/api/jobs/{id}/resume", JOB_ID)))
                .andExpect(status().isNoContent()).andExpect(content().string(""));

        verify(jobService).pauseJob(APPLICATION_ID, JOB_ID);
        verify(jobService).resumeJob(APPLICATION_ID, JOB_ID);
    }

    @Test
    void scheduleGetAndPutUseScheduleIdAndAuthenticatedApplication() throws Exception {
        when(scheduleService.getJobSchedule(APPLICATION_ID, SCHEDULE_ID)).thenReturn(new JobScheduleResponse(
                SCHEDULE_ID, ScheduleType.FIXED_INTERVAL, null, 60L, null, null, Instant.now(), null, 0));

        mvc.perform(auth(get("/api/jobs/schedules/{id}", SCHEDULE_ID)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(SCHEDULE_ID.toString()));
        mvc.perform(auth(put("/api/jobs/schedules/{id}", SCHEDULE_ID)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduleType\":\"FIXED_INTERVAL\",\"intervalSeconds\":60}"))
                .andExpect(status().isNoContent()).andExpect(content().string(""));

        verify(scheduleService).updateJobSchedule(APPLICATION_ID, SCHEDULE_ID,
                new JobScheduleRequest(ScheduleType.FIXED_INTERVAL, null, 60L, null, null, null));
    }

    @Test
    void historyEndpointsReturnEmptyListsForNoMatches() throws Exception {
        when(executionService.getJobExecutions(APPLICATION_ID, JOB_ID)).thenReturn(List.of());
        when(attemptService.getJobAttempts(APPLICATION_ID, EXECUTION_ID)).thenReturn(List.of());

        mvc.perform(auth(get("/api/jobs/{id}/executions", JOB_ID)))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(auth(get("/api/jobs/executions/{id}/attempts", EXECUTION_ID)))
                .andExpect(status().isOk()).andExpect(content().json("[]"));

        verify(executionService).getJobExecutions(APPLICATION_ID, JOB_ID);
        verify(attemptService).getJobAttempts(APPLICATION_ID, EXECUTION_ID);
    }

    @Test
    void invalidCreateAndNestedScheduleReturn400BeforeService() throws Exception {
        mvc.perform(auth(post("/api/jobs")).contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_JSON.replace("Test job", " ")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.name").exists());
        mvc.perform(auth(post("/api/jobs")).contentType(MediaType.APPLICATION_JSON)
                        .content(CREATE_JSON.replace("\"intervalSeconds\":60", "\"intervalSeconds\":0")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(jobService);
    }

    @Test
    void invalidPatchAndScheduleUpdateReturn400BeforeService() throws Exception {
        mvc.perform(auth(patch("/api/jobs/{id}", JOB_ID)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxRetry\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(auth(put("/api/jobs/schedules/{id}", SCHEDULE_ID)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduleType\":\"ONCE\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(jobService, scheduleService);
    }

    @Test
    void malformedJsonAndInvalidUuidReturn400ProblemDetails() throws Exception {
        mvc.perform(auth(post("/api/jobs")).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(auth(get("/api/jobs/not-a-uuid")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(jobService);
    }

    @Test
    void missingOrForeignJobAndScheduleReturn404ProblemDetails() throws Exception {
        when(jobService.getJob(APPLICATION_ID, JOB_ID))
                .thenThrow(new ResourceNotFoundException("Job not found " + JOB_ID));
        when(scheduleService.getJobSchedule(APPLICATION_ID, SCHEDULE_ID))
                .thenThrow(new ResourceNotFoundException("Job schedule not found " + SCHEDULE_ID));

        mvc.perform(auth(get("/api/jobs/{id}", JOB_ID)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Job not found " + JOB_ID));
        mvc.perform(auth(get("/api/jobs/schedules/{id}", SCHEDULE_ID)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidCronAndTimezoneReturn400ProblemDetails() throws Exception {
        when(jobService.createJob(eq(APPLICATION_ID), any(JobCreateRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid cron expression"))
                .thenThrow(new ZoneRulesException("Unknown time-zone ID"));
        String cronRequest = """
                {"name":"Test job","targetUrl":"https://example.com","httpMethod":"GET","maxRetry":3,
                 "schedule":{"scheduleType":"CRON","cronExpression":"invalid","timezone":"invalid"}}
                """;

        for (int i = 0; i < 2; i++) {
            mvc.perform(auth(post("/api/jobs")).contentType(MediaType.APPLICATION_JSON).content(cronRequest))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Invalid request parameters."));
        }
    }

    @Test
    void missingAndUnknownApiKeysCannotReachController() throws Exception {
        mvc.perform(get("/api/jobs").servletPath("/api/jobs"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/jobs").servletPath("/api/jobs").header("X-API-Key", "b".repeat(43)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(jobService);
    }

    @Test
    void disabledApplicationCannotReachController() throws Exception {
        ClientApplication disabled = new ClientApplication();
        disabled.setApplicationState(ApplicationState.DISABLED);
        when(applicationRepository.findByApiKeyHash(ApiKeyGenerator.hashApiKey(API_KEY)))
                .thenReturn(Optional.of(disabled));

        mvc.perform(auth(get("/api/jobs"))).andExpect(status().isUnauthorized());
        verifyNoInteractions(jobService);
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request) {
        return request.header("X-API-Key", API_KEY).with(servletRequest -> {
            servletRequest.setServletPath(servletRequest.getRequestURI());
            return servletRequest;
        });
    }

    private JobResponse jobResponse() {
        return new JobResponse(JOB_ID, "Test job", "https://example.com", HttpMethod.GET,
                null, JobState.ACTIVE, 3, Instant.parse("2026-01-01T00:00:00Z"), null);
    }
}
