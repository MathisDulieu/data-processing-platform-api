package com.dataprocessing.api.repository;

import com.dataprocessing.api.model.Transaction;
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
public class TransactionRepository {

    private static final String SELECT_ALL = "SELECT id, reference, label, amount, currency, date, category, uploaded_file_id, created_at FROM transactions ORDER BY date DESC";
    private static final String SELECT_BY_ID = "SELECT id, reference, label, amount, currency, date, category, uploaded_file_id, created_at FROM transactions WHERE id = ?";
    private static final String COUNT_BY_UPLOADED_FILE_ID = "SELECT COUNT(*) FROM transactions WHERE uploaded_file_id = ?";

    private final JdbcTemplate jdbcTemplate;

    public List<Transaction> findAll() {
        return jdbcTemplate.query(SELECT_ALL, (rs, rowNum) -> this.mapTransaction(rs));
    }

    public Optional<Transaction> findById(final Long id) {
        return jdbcTemplate.query(SELECT_BY_ID, this::mapResultSet, id);
    }

    public long countByUploadedFileId(final Long uploadedFileId) {
        return jdbcTemplate.queryForObject(COUNT_BY_UPLOADED_FILE_ID, Long.class, uploadedFileId);
    }

    private Optional<Transaction> mapResultSet(final ResultSet rs) throws SQLException {
        if (rs.next()) {
            return Optional.of(mapTransaction(rs));
        }
        return Optional.empty();
    }

    private Transaction mapTransaction(final ResultSet rs) throws SQLException {
        return Transaction.builder()
            .id(rs.getLong("id"))
            .reference(rs.getString("reference"))
            .label(rs.getString("label"))
            .amount(rs.getBigDecimal("amount"))
            .currency(rs.getString("currency"))
            .date(rs.getDate("date").toLocalDate())
            .category(rs.getString("category"))
            .uploadedFileId(rs.getLong("uploaded_file_id"))
            .createdAt(this.toLocalDateTime(rs.getTimestamp("created_at")))
            .build();
    }

    private LocalDateTime toLocalDateTime(final Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
