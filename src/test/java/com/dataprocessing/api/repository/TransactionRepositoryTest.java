package com.dataprocessing.api.repository;

import com.dataprocessing.api.ApiConfigurationTests;
import com.dataprocessing.api.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(ApiConfigurationTests.class)
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long uploadedFileId;
    private Long transactionId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE transactions RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE uploaded_files RESTART IDENTITY CASCADE");

        uploadedFileId = jdbcTemplate.queryForObject(
            "INSERT INTO uploaded_files (filename, mime_type, content, status) VALUES (?, ?, ?, ?) RETURNING id",
            Long.class, "transactions.csv", "text/csv", "id,label\n1,test".getBytes(), "PROCESSED"
        );

        transactionId = jdbcTemplate.queryForObject(
            "INSERT INTO transactions (reference, label, amount, currency, date, category, uploaded_file_id) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id",
            Long.class, "REF-001", "Grocery shopping", new BigDecimal("42.50"), "EUR",
            Date.valueOf(LocalDate.of(2025, 1, 15)), "Food", uploadedFileId
        );
    }

    @Test
    void shouldReturnAllTransactions() {
        // Arrange
        Long secondTransactionId = jdbcTemplate.queryForObject(
            "INSERT INTO transactions (reference, label, amount, currency, date, category, uploaded_file_id) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id",
            Long.class,
            "REF-002", "Salary", new BigDecimal("2000.00"), "EUR",
            Date.valueOf(LocalDate.of(2025, 1, 20)), "Income", uploadedFileId
        );

        // Act
        List<Transaction> transactions = transactionRepository.findAll();

        // Assert
        Transaction expectedSalary = Transaction.builder()
            .id(secondTransactionId)
            .reference("REF-002")
            .label("Salary")
            .amount(new BigDecimal("2000.00"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 20))
            .category("Income")
            .uploadedFileId(uploadedFileId)
            .createdAt(transactions.get(0).createdAt())
            .build();

        Transaction expectedGrocery = Transaction.builder()
            .id(transactionId)
            .reference("REF-001")
            .label("Grocery shopping")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("Food")
            .uploadedFileId(uploadedFileId)
            .createdAt(transactions.get(1).createdAt())
            .build();

        assertThat(transactions).containsExactly(expectedSalary, expectedGrocery);
    }

    @Test
    void shouldReturnTransaction() {
        // Arrange

        // Act
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);

        // Assert
        assertThat(transaction).isPresent();
        assertThat(transaction.get().id()).isEqualTo(transactionId);
        assertThat(transaction.get().reference()).isEqualTo("REF-001");
        assertThat(transaction.get().label()).isEqualTo("Grocery shopping");
        assertThat(transaction.get().amount()).isEqualTo(new BigDecimal("42.50"));
        assertThat(transaction.get().currency()).isEqualTo("EUR");
        assertThat(transaction.get().date()).isEqualTo("2025-01-15");
        assertThat(transaction.get().category()).isEqualTo("Food");
        assertThat(transaction.get().uploadedFileId()).isEqualTo(uploadedFileId);
        assertThat(transaction.get().createdAt()).isNotNull();
    }

    @Test
    void shouldReturnEmpty_whenIdDoesNotExist() {
        // Arrange

        // Act
        Optional<Transaction> transaction = transactionRepository.findById(8L);

        // Assert
        assertThat(transaction).isEmpty();
    }

    @Test
    void shouldCountTransactionsByUploadedFileId() {
        // Arrange
        jdbcTemplate.update(
            "INSERT INTO transactions (reference, label, amount, currency, date, category, uploaded_file_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
            "REF-002", "Salary", new BigDecimal("2000.00"), "EUR",
            Date.valueOf(LocalDate.of(2025, 1, 20)), "Income", uploadedFileId
        );

        // Act
        long count = transactionRepository.countByUploadedFileId(uploadedFileId);

        // Assert
        assertThat(count).isEqualTo(2);
    }

}
