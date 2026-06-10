package com.dataprocessing.api.repository;

import com.dataprocessing.api.model.UploadedFile;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

@Repository
@RequiredArgsConstructor
public class UploadedFileRepository {

    private static final String INSERT = "INSERT INTO uploaded_files (filename, mime_type, content, status) VALUES (?, ?, ?, ?)";
    private static final String SELECT_ALL = "SELECT id, filename, mime_type, content, status, uploaded_at FROM uploaded_files ORDER BY uploaded_at DESC";
    private static final String SELECT_BY_ID = "SELECT id, filename, mime_type, content, status, uploaded_at FROM uploaded_files WHERE id = ?";
    private static final String DELETE = "DELETE FROM uploaded_files WHERE id = ?";
    private static final String UPDATE_STATUS = "UPDATE uploaded_files SET status = ? WHERE id = ?";

    private final JdbcTemplate jdbcTemplate;

    public Long save(final UploadedFile uploadedFile) {
        final KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);

            statement.setString(1, uploadedFile.filename());
            statement.setString(2, uploadedFile.mimeType());
            statement.setBytes(3, uploadedFile.content());
            statement.setString(4, uploadedFile.status());

            return statement;
        }, keyHolder);

        return (Long) requireNonNull(keyHolder.getKeys()).get("id");
    }

    public List<UploadedFile> findAll() {
        return jdbcTemplate.query(SELECT_ALL, (rs, rowNum) -> this.mapUploadedFile(rs));
    }

    public Optional<UploadedFile> findById(final Long id) {
        return jdbcTemplate.query(SELECT_BY_ID, this::mapResultSet, id);
    }

    public void delete(final Long id) {
        jdbcTemplate.update(DELETE, id);
    }

    public void updateStatus(final Long id, final String status) {
        jdbcTemplate.update(UPDATE_STATUS, status, id);
    }

    private Optional<UploadedFile> mapResultSet(final ResultSet rs) throws SQLException {
        if (rs.next()) {
            return Optional.of(mapUploadedFile(rs));
        }
        return Optional.empty();
    }

    private UploadedFile mapUploadedFile(final ResultSet rs) throws SQLException {
        return UploadedFile.builder()
            .id(rs.getLong("id"))
            .filename(rs.getString("filename"))
            .mimeType(rs.getString("mime_type"))
            .content(rs.getBytes("content"))
            .status(rs.getString("status"))
            .uploadedAt(this.toLocalDateTime(rs.getTimestamp("uploaded_at")))
            .build();
    }

    private LocalDateTime toLocalDateTime(final Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
