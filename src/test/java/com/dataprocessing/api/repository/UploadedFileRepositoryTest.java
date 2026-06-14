package com.dataprocessing.api.repository;

import com.dataprocessing.api.ApiConfigurationTests;
import com.dataprocessing.api.model.UploadedFile;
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
class UploadedFileRepositoryTest {

    @Autowired
    private UploadedFileRepository uploadedFileRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long uploadedFileId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE uploaded_files RESTART IDENTITY CASCADE");
        uploadedFileId = jdbcTemplate.queryForObject("INSERT INTO uploaded_files (filename, mime_type, content, status) VALUES (?, ?, ?, ?) RETURNING id", Long.class, "transactions.csv", "text/csv", "id,label\n1,test".getBytes(), "PENDING");
    }

    @Test
    void shouldSaveUploadedFile() {
        // Arrange
        UploadedFile uploadedFile = UploadedFile.builder()
            .filename("new-file.csv")
            .mimeType("text/csv")
            .content("a,b,c".getBytes())
            .status("PENDING")
            .build();

        // Act
        Long uploadedFileId = uploadedFileRepository.save(uploadedFile);

        // Assert
        Optional<UploadedFile> savedUploadedFile = uploadedFileRepository.findById(uploadedFileId);

        assertThat(uploadedFileId).isNotNull();
        assertThat(savedUploadedFile).isPresent();
        assertThat(savedUploadedFile.get().filename()).isEqualTo("new-file.csv");
        assertThat(savedUploadedFile.get().mimeType()).isEqualTo("text/csv");
        assertThat(savedUploadedFile.get().content()).isEqualTo("a,b,c".getBytes());
        assertThat(savedUploadedFile.get().status()).isEqualTo("PENDING");
        assertThat(savedUploadedFile.get().uploadedAt()).isNotNull();
    }

    @Test
    void shouldReturnAllUploadedFiles() {
        // Arrange
        Long secondUploadedFileId = jdbcTemplate.queryForObject(
            "INSERT INTO uploaded_files (filename, mime_type, content, status) VALUES (?, ?, ?, ?) RETURNING id",
            Long.class,
            "transactions2.csv", "text/csv", "id,label\n2,test2".getBytes(), "PROCESSED"
        );

        // Act
        List<UploadedFile> uploadedFiles = uploadedFileRepository.findAll();

        // Assert
        assertThat(uploadedFiles).hasSize(2);

        UploadedFile second = uploadedFiles.getFirst();
        assertThat(second.id()).isEqualTo(secondUploadedFileId);
        assertThat(second.filename()).isEqualTo("transactions2.csv");
        assertThat(second.mimeType()).isEqualTo("text/csv");
        assertThat(second.content()).isEqualTo("id,label\n2,test2".getBytes());
        assertThat(second.status()).isEqualTo("PROCESSED");
        assertThat(second.uploadedAt()).isNotNull();

        UploadedFile first = uploadedFiles.getLast();
        assertThat(first.id()).isEqualTo(uploadedFileId);
        assertThat(first.filename()).isEqualTo("transactions.csv");
        assertThat(first.mimeType()).isEqualTo("text/csv");
        assertThat(first.content()).isEqualTo("id,label\n1,test".getBytes());
        assertThat(first.status()).isEqualTo("PENDING");
        assertThat(first.uploadedAt()).isNotNull();
    }

    @Test
    void shouldReturnUploadedFile() {
        // Arrange

        // Act
        Optional<UploadedFile> uploadedFile = uploadedFileRepository.findById(uploadedFileId);

        // Assert
        assertThat(uploadedFile).isPresent();
        assertThat(uploadedFile.get().id()).isEqualTo(uploadedFileId);
        assertThat(uploadedFile.get().filename()).isEqualTo("transactions.csv");
        assertThat(uploadedFile.get().mimeType()).isEqualTo("text/csv");
        assertThat(uploadedFile.get().status()).isEqualTo("PENDING");
        assertThat(uploadedFile.get().uploadedAt()).isNotNull();
    }

    @Test
    void shouldReturnEmpty_whenIdDoesNotExist() {
        // Arrange

        // Act
        Optional<UploadedFile> uploadedFile = uploadedFileRepository.findById(8L);

        // Assert
        assertThat(uploadedFile).isEmpty();
    }

    @Test
    void shouldDeleteUploadedFile() {
        // Arrange

        // Act
        uploadedFileRepository.delete(uploadedFileId);

        // Assert
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM uploaded_files WHERE id = ?",
            Integer.class,
            uploadedFileId
        );

        assertThat(count).isZero();
    }

    @Test
    void shouldUpdateStatus() {
        // Arrange

        // Act
        uploadedFileRepository.updateStatus(uploadedFileId, "PROCESSED");

        // Assert
        String status = jdbcTemplate.queryForObject(
            "SELECT status FROM uploaded_files WHERE id = ?",
            String.class,
            uploadedFileId
        );

        assertThat(status).isEqualTo("PROCESSED");
    }

}
