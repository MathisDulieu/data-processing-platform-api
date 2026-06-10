package com.dataprocessing.api.repository;

import com.dataprocessing.api.model.ImportLog;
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
public class ImportLogRepository {

    private static final String SELECT_LATEST = "SELECT id, uploaded_file_id, status, total_records, valid_records, rejected_records, error_message, started_at, finished_at FROM import_logs ORDER BY started_at DESC LIMIT 1";

    private final JdbcTemplate jdbcTemplate;

    public Optional<ImportLog> findLatest() {
        return jdbcTemplate.query(SELECT_LATEST, this::mapResultSet);
    }

    private Optional<ImportLog> mapResultSet(final ResultSet rs) throws SQLException {
        if (rs.next()) {
            return Optional.of(mapImportLog(rs));
        }
        return Optional.empty();
    }

    private ImportLog mapImportLog(final ResultSet rs) throws SQLException {
        return ImportLog.builder()
            .id(rs.getLong("id"))
            .uploadedFileId(rs.getLong("uploaded_file_id"))
            .status(rs.getString("status"))
            .totalRecords(rs.getObject("total_records", Integer.class))
            .validRecords(rs.getObject("valid_records", Integer.class))
            .rejectedRecords(rs.getObject("rejected_records", Integer.class))
            .errorMessage(rs.getString("error_message"))
            .startedAt(this.toLocalDateTime(rs.getTimestamp("started_at")))
            .finishedAt(this.toLocalDateTime(rs.getTimestamp("finished_at")))
            .build();
    }

    private LocalDateTime toLocalDateTime(final Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
