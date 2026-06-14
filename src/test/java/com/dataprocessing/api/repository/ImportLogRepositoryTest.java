package com.dataprocessing.api.repository;

import com.dataprocessing.api.ApiConfigurationTests;
import com.dataprocessing.api.model.ImportLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(ApiConfigurationTests.class)
class ImportLogRepositoryTest {

    @Autowired
    private ImportLogRepository importLogRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long uploadedFileId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE import_logs RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE uploaded_files RESTART IDENTITY CASCADE");

        uploadedFileId = jdbcTemplate.queryForObject(
            "INSERT INTO uploaded_files (filename, mime_type, content, status) VALUES (?, ?, ?, ?) RETURNING id",
            Long.class, "transactions.csv", "text/csv", "id,label\n1,test".getBytes(), "PROCESSED"
        );

        jdbcTemplate.update(
            "INSERT INTO import_logs (uploaded_file_id, status, total_records, valid_records, rejected_records, error_message, started_at, finished_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            uploadedFileId, "COMPLETED", 100, 95, 5, null,
            Timestamp.valueOf(LocalDateTime.of(2025, 1, 15, 10, 0, 0)),
            Timestamp.valueOf(LocalDateTime.of(2025, 1, 15, 10, 1, 0))
        );
    }

    @Test
    void shouldReturnLatestImportLog() {
        // Arrange
        Long secondImportLogId = jdbcTemplate.queryForObject(
            "INSERT INTO import_logs (uploaded_file_id, status, total_records, valid_records, rejected_records, error_message, started_at, finished_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id",
            Long.class,
            uploadedFileId, "FAILED", 50, 0, 0, "Unreadable file",
            Timestamp.valueOf(LocalDateTime.of(2025, 1, 16, 10, 0, 0)),
            Timestamp.valueOf(LocalDateTime.of(2025, 1, 16, 10, 0, 30))
        );

        // Act
        Optional<ImportLog> importLog = importLogRepository.findLatest();

        // Assert
        ImportLog expectedImportLog = ImportLog.builder()
            .id(secondImportLogId)
            .uploadedFileId(uploadedFileId)
            .status("FAILED")
            .totalRecords(50)
            .validRecords(0)
            .rejectedRecords(0)
            .errorMessage("Unreadable file")
            .startedAt(LocalDateTime.of(2025, 1, 16, 10, 0, 0))
            .finishedAt(LocalDateTime.of(2025, 1, 16, 10, 0, 30))
            .build();

        assertThat(importLog).isPresent().get().isEqualTo(expectedImportLog);
    }

    @Test
    void shouldReturnEmpty_whenNoImportLogExists() {
        // Arrange
        jdbcTemplate.execute("TRUNCATE TABLE import_logs RESTART IDENTITY CASCADE");

        // Act
        Optional<ImportLog> importLog = importLogRepository.findLatest();

        // Assert
        assertThat(importLog).isEmpty();
    }

}
