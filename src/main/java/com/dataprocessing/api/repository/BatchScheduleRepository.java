package com.dataprocessing.api.repository;

import com.dataprocessing.api.model.BatchSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BatchScheduleRepository {

    private static final String SELECT_CURRENT = "SELECT id, enabled, schedule_type, cron_expression, fixed_delay_ms, last_execution_at, next_execution_at, created_at, updated_at FROM batch_schedules LIMIT 1";
    private static final String UPDATE = "UPDATE batch_schedules SET enabled = ?, schedule_type = ?, cron_expression = ?, fixed_delay_ms = ?, updated_at = NOW() WHERE id = ?";
    private static final String UPDATE_EXECUTION_TIMES = "UPDATE batch_schedules SET last_execution_at = ?, next_execution_at = ?, updated_at = NOW() WHERE id = ?";

    private final JdbcTemplate jdbcTemplate;

    public Optional<BatchSchedule> findCurrent() {
        return jdbcTemplate.query(SELECT_CURRENT, this::mapResultSet);
    }

    public void update(final BatchSchedule batchSchedule) {
        jdbcTemplate.update(UPDATE, batchSchedule.enabled(), batchSchedule.scheduleType(), batchSchedule.cronExpression(), batchSchedule.fixedDelayMs(), batchSchedule.id());
    }

    public void updateExecutionTimes(final Long id, final LocalDateTime lastExecutionAt, final LocalDateTime nextExecutionAt) {
        jdbcTemplate.update(
            UPDATE_EXECUTION_TIMES,
            lastExecutionAt != null ? Timestamp.valueOf(lastExecutionAt) : null,
            nextExecutionAt != null ? Timestamp.valueOf(nextExecutionAt) : null,
            id
        );
    }

    private Optional<BatchSchedule> mapResultSet(final ResultSet rs) throws SQLException {
        if (rs.next()) {
            return Optional.of(mapBatchSchedule(rs));
        }
        return Optional.empty();
    }

    private BatchSchedule mapBatchSchedule(final ResultSet rs) throws SQLException {
        return BatchSchedule.builder()
            .id(rs.getLong("id"))
            .enabled(rs.getBoolean("enabled"))
            .scheduleType(rs.getString("schedule_type"))
            .cronExpression(rs.getString("cron_expression"))
            .fixedDelayMs(rs.getObject("fixed_delay_ms", Long.class))
            .lastExecutionAt(this.toLocalDateTime(rs.getTimestamp("last_execution_at")))
            .nextExecutionAt(this.toLocalDateTime(rs.getTimestamp("next_execution_at")))
            .createdAt(this.toLocalDateTime(rs.getTimestamp("created_at")))
            .updatedAt(this.toLocalDateTime(rs.getTimestamp("updated_at")))
            .build();
    }

    private LocalDateTime toLocalDateTime(final Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
