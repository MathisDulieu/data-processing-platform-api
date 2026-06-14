package com.dataprocessing.api.repository;

import com.dataprocessing.api.ApiConfigurationTests;
import com.dataprocessing.api.model.RejectedTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(ApiConfigurationTests.class)
class RejectedTransactionRepositoryTest {

    @Autowired
    private RejectedTransactionRepository rejectedTransactionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long uploadedFileId;
    private Long importLogId;
    private Long rejectedTransactionId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE rejected_transactions RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE import_logs RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE uploaded_files RESTART IDENTITY CASCADE");

        uploadedFileId = jdbcTemplate.queryForObject(
            "INSERT INTO uploaded_files (filename, mime_type, content, status) VALUES (?, ?, ?, ?) RETURNING id",
            Long.class, "transactions.csv", "text/csv", "id,label\n1,test".getBytes(), "PROCESSED"
        );

        importLogId = jdbcTemplate.queryForObject(
            "INSERT INTO import_logs (uploaded_file_id, status, total_records, valid_records, rejected_records, started_at, finished_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW()) RETURNING id",
            Long.class, uploadedFileId, "COMPLETED", 10, 9, 1
        );

        rejectedTransactionId = jdbcTemplate.queryForObject(
            "INSERT INTO rejected_transactions (import_log_id, reference, field, reason) VALUES (?, ?, ?, ?) RETURNING id",
            Long.class, importLogId, "REF-999", "amount", "Amount is not a valid number"
        );
    }

    @Test
    void shouldReturnAllRejectedTransactions() {
        // Arrange
        Long secondRejectedTransactionId = jdbcTemplate.queryForObject(
            "INSERT INTO rejected_transactions (import_log_id, reference, field, reason) VALUES (?, ?, ?, ?) RETURNING id",
            Long.class,
            importLogId, "REF-998", "date", "Date format is invalid"
        );

        // Act
        List<RejectedTransaction> rejectedTransactions = rejectedTransactionRepository.findAll();

        // Assert
        RejectedTransaction expectedSecond = RejectedTransaction.builder()
            .id(secondRejectedTransactionId)
            .importLogId(importLogId)
            .reference("REF-998")
            .field("date")
            .reason("Date format is invalid")
            .rejectedAt(rejectedTransactions.get(0).rejectedAt())
            .build();

        RejectedTransaction expectedFirst = RejectedTransaction.builder()
            .id(rejectedTransactionId)
            .importLogId(importLogId)
            .reference("REF-999")
            .field("amount")
            .reason("Amount is not a valid number")
            .rejectedAt(rejectedTransactions.get(1).rejectedAt())
            .build();

        assertThat(rejectedTransactions).containsExactly(expectedSecond, expectedFirst);
    }

    @Test
    void shouldReturnRejectedTransaction_whenIdExists() {
        // Arrange

        // Act
        Optional<RejectedTransaction> rejectedTransaction = rejectedTransactionRepository.findById(rejectedTransactionId);

        // Assert
        assertThat(rejectedTransaction).isPresent();
        assertThat(rejectedTransaction.get().id()).isEqualTo(rejectedTransactionId);
        assertThat(rejectedTransaction.get().importLogId()).isEqualTo(importLogId);
        assertThat(rejectedTransaction.get().reference()).isEqualTo("REF-999");
        assertThat(rejectedTransaction.get().field()).isEqualTo("amount");
        assertThat(rejectedTransaction.get().reason()).isEqualTo("Amount is not a valid number");
        assertThat(rejectedTransaction.get().rejectedAt()).isNotNull();
    }

    @Test
    void shouldReturnEmpty_whenIdDoesNotExist() {
        // Arrange

        // Act
        Optional<RejectedTransaction> rejectedTransaction = rejectedTransactionRepository.findById(8L);

        // Assert
        assertThat(rejectedTransaction).isEmpty();
    }

    @Test
    void shouldCountRejectedTransactionsByUploadedFileId() {
        // Arrange
        jdbcTemplate.update(
            "INSERT INTO rejected_transactions (import_log_id, reference, field, reason) VALUES (?, ?, ?, ?)",
            importLogId, "REF-998", "date", "Date format is invalid"
        );

        // Act
        long count = rejectedTransactionRepository.countByUploadedFileId(uploadedFileId);

        // Assert
        assertThat(count).isEqualTo(2);
    }

}
