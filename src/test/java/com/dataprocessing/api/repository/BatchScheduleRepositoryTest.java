package com.dataprocessing.api.repository;

import com.dataprocessing.api.ApiConfigurationTests;
import com.dataprocessing.api.model.BatchSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(ApiConfigurationTests.class)
class BatchScheduleRepositoryTest {

    @Autowired
    private BatchScheduleRepository batchScheduleRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long scheduleId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE batch_schedules RESTART IDENTITY CASCADE");
        scheduleId = jdbcTemplate.queryForObject("INSERT INTO batch_schedules (enabled, schedule_type, cron_expression, fixed_delay_ms) VALUES (?, ?, ?, ?) RETURNING id", Long.class, true, "CRON", "0 0 * * *", null);
    }

    @Test
    void shouldReturnCurrentBatchSchedule() {
        // Arrange

        // Act
        Optional<BatchSchedule> batchSchedule = batchScheduleRepository.findCurrent();

        // Assert
        assertThat(batchSchedule).isPresent();
        assertThat(batchSchedule.get().id()).isEqualTo(scheduleId);
        assertThat(batchSchedule.get().enabled()).isTrue();
        assertThat(batchSchedule.get().scheduleType()).isEqualTo("CRON");
        assertThat(batchSchedule.get().cronExpression()).isEqualTo("0 0 * * *");
        assertThat(batchSchedule.get().fixedDelayMs()).isNull();
        assertThat(batchSchedule.get().lastExecutionAt()).isNull();
        assertThat(batchSchedule.get().nextExecutionAt()).isNull();
        assertThat(batchSchedule.get().createdAt()).isNotNull();
        assertThat(batchSchedule.get().updatedAt()).isNotNull();
    }

    @Test
    void shouldReturnEmpty_whenNoScheduleExists() {
        // Arrange
        jdbcTemplate.execute("TRUNCATE TABLE batch_schedules RESTART IDENTITY CASCADE");

        // Act
        Optional<BatchSchedule> batchSchedule = batchScheduleRepository.findCurrent();

        // Assert
        assertThat(batchSchedule).isEmpty();
    }

    @Test
    void shouldUpdateBatchSchedule() {
        // Arrange
        BatchSchedule updatedSchedule = BatchSchedule.builder()
            .id(scheduleId)
            .enabled(false)
            .scheduleType("FIXED_DELAY")
            .cronExpression(null)
            .fixedDelayMs(60000L)
            .build();

        // Act
        batchScheduleRepository.update(updatedSchedule);

        // Assert
        Optional<BatchSchedule> batchSchedule = batchScheduleRepository.findCurrent();

        assertThat(batchSchedule).isPresent();
        assertThat(batchSchedule.get().enabled()).isFalse();
        assertThat(batchSchedule.get().scheduleType()).isEqualTo("FIXED_DELAY");
        assertThat(batchSchedule.get().cronExpression()).isNull();
        assertThat(batchSchedule.get().fixedDelayMs()).isEqualTo(60000L);
    }

    @Test
    void shouldUpdateExecutionTimes() {
        // Arrange
        LocalDateTime lastExecutionAt = LocalDateTime.of(2025, 1, 15, 10, 0);
        LocalDateTime nextExecutionAt = LocalDateTime.of(2025, 1, 16, 10, 0);

        // Act
        batchScheduleRepository.updateExecutionTimes(scheduleId, lastExecutionAt, nextExecutionAt);

        // Assert
        Optional<BatchSchedule> batchSchedule = batchScheduleRepository.findCurrent();

        assertThat(batchSchedule).isPresent();
        assertThat(batchSchedule.get().lastExecutionAt()).isEqualTo(lastExecutionAt);
        assertThat(batchSchedule.get().nextExecutionAt()).isEqualTo(nextExecutionAt);
    }

}
