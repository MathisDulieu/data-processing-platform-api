package com.dataprocessing.api.repository;

import com.dataprocessing.api.model.RejectedTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RejectedTransactionRepository {

    private static final String SELECT_ALL = "SELECT id, import_log_id, reference, field, reason, rejected_at FROM rejected_transactions ORDER BY rejected_at DESC";
    private static final String SELECT_BY_ID = "SELECT id, import_log_id, reference, field, reason, rejected_at FROM rejected_transactions WHERE id = ?";
    private static final String COUNT_BY_UPLOADED_FILE_ID = "SELECT COUNT(*) FROM rejected_transactions rt JOIN import_logs il ON rt.import_log_id = il.id WHERE il.uploaded_file_id = ?";

    private final JdbcTemplate jdbcTemplate;

    public List<RejectedTransaction> findAll() {
        return jdbcTemplate.query(SELECT_ALL, (rs, rowNum) -> this.mapRejectedTransaction(rs));
    }

    public Optional<RejectedTransaction> findById(final Long id) {
        return jdbcTemplate.query(SELECT_BY_ID, this::mapResultSet, id);
    }

    public long countByUploadedFileId(final Long uploadedFileId) {
        return jdbcTemplate.queryForObject(COUNT_BY_UPLOADED_FILE_ID, Long.class, uploadedFileId);
    }

    private Optional<RejectedTransaction> mapResultSet(final ResultSet rs) throws SQLException {
        if (rs.next()) {
            return Optional.of(mapRejectedTransaction(rs));
        }
        return Optional.empty();
    }

    private RejectedTransaction mapRejectedTransaction(final ResultSet rs) throws SQLException {
        return RejectedTransaction.builder()
            .id(rs.getLong("id"))
            .importLogId(rs.getLong("import_log_id"))
            .reference(rs.getString("reference"))
            .field(rs.getString("field"))
            .reason(rs.getString("reason"))
            .rejectedAt(this.toLocalDateTime(rs.getTimestamp("rejected_at")))
            .build();
    }

    private LocalDateTime toLocalDateTime(final Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
