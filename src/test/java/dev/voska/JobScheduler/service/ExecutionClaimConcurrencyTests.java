package dev.voska.JobScheduler.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.datasource.url=${SCHEDULER_TEST_DB_URL}")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIfEnvironmentVariable(named = "SCHEDULER_TEST_DB_URL", matches = "jdbc:postgresql:.*")
@Import(ExecutionClaimService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ExecutionClaimConcurrencyTests {
    @Autowired private JdbcTemplate db;
    @Autowired private ExecutionClaimService claims;
    private final UUID client = UUID.randomUUID();
    private final UUID job = UUID.randomUUID();
    private final UUID first = UUID.randomUUID();

    @BeforeEach
    void seed() {
        db.update("""
                INSERT INTO client_applications (id,name,api_key_hash,application_state,created_at)
                VALUES (?, 'test', ?, 'ACTIVE', now())
                """, client, client.toString());
        db.update("""
                INSERT INTO jobs (id,name,target_url,http_method,job_state,max_retry,created_at,client_application_id)
                VALUES (?, 'test', 'https://example.invalid', 'GET', 'ACTIVE', 0, now(), ?)
                """, job, client);
        enqueue(first, 2);
    }

    private void enqueue(UUID id, int secondsAgo) {
        db.update("""
                INSERT INTO job_executions (id,job_id,scheduled_at,job_execution_state)
                VALUES (?, ?, now() - make_interval(secs => ?), 'QUEUED')
                """, id, job, secondsAgo);
    }

    @AfterEach
    void cleanup() {
        db.update("DELETE FROM job_executions WHERE job_id = ?", job);
        db.update("DELETE FROM jobs WHERE id = ?", job);
        db.update("DELETE FROM client_applications WHERE id = ?", client);
    }

    @Test
    void exactlyOneThreadClaimsSameExecution() throws Exception {
        race(first);
    }

    @Test
    void onlyOldestSiblingCanRun() throws Exception {
        UUID second = UUID.randomUUID();
        enqueue(second, 1);
        race(second);
        assertEquals("QUEUED", db.queryForObject(
                "SELECT job_execution_state FROM job_executions WHERE id = ?", String.class, second));
    }

    private void race(UUID other) throws Exception {
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<Boolean> a = pool.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return claims.claim(first);
            });
            Future<Boolean> b = pool.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return claims.claim(other);
            });
            assertNotEquals(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
        }
        assertEquals(1, db.queryForObject("""
                SELECT count(*) FROM job_executions
                WHERE id = ? AND job_execution_state = 'RUNNING' AND started_at IS NOT NULL
                """, Integer.class, first));
    }
}
