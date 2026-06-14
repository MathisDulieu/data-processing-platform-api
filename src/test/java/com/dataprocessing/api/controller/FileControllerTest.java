package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.file.FileDetailsResponse;
import com.dataprocessing.api.dto.file.FileResponse;
import com.dataprocessing.api.dto.file.FileUploadResponse;
import com.dataprocessing.api.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FileController.class)
@ActiveProfiles("test")
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FileService fileService;

    @Test
    void shouldUploadFile() throws Exception {
        // Arrange
        FileUploadResponse fileUploadResponse = FileUploadResponse.builder()
            .id(1L)
            .filename("transactions.csv")
            .status("PENDING")
            .build();

        when(fileService.upload(any())).thenReturn(fileUploadResponse);

        MockMultipartFile file = new MockMultipartFile("file", "transactions.csv", "text/csv", "a,b,c".getBytes());

        // Act & Assert
        String expectedJsonResponse = """
            {
              "id": 1,
              "filename": "transactions.csv",
              "status": "PENDING"
            }
            """;

        mockMvc.perform(multipart("/files/upload").file(file))
            .andExpect(status().isCreated())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));

        verify(fileService).upload(file);
    }

    @Test
    void shouldReturnAllFiles() throws Exception {
        // Arrange
        FileResponse fileResponse1 = FileResponse.builder()
            .id(1L)
            .filename("transactions.csv")
            .status("PENDING")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        FileResponse fileResponse2 = FileResponse.builder()
            .id(2L)
            .filename("transactions.json")
            .status("PENDING")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 1))
            .build();

        when(fileService.findAll()).thenReturn(List.of(fileResponse1, fileResponse2));

        // Act & Assert
        String expectedJsonResponse = """
            [
              {
                "id": 1,
                "filename": "transactions.csv",
                "status": "PENDING",
                "uploadedAt": "2025-01-15T10:00:00"
              },
              {
                "id": 2,
                "filename": "transactions.json",
                "status": "PENDING",
                "uploadedAt": "2025-01-15T10:01:00"
              }
            ]
            """;

        mockMvc.perform(get("/files"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }

    @Test
    void shouldReturnFileDetailsById() throws Exception {
        // Arrange
        FileDetailsResponse fileDetailsResponse = FileDetailsResponse.builder()
            .id(1L)
            .filename("transactions.csv")
            .mimeType("text/csv")
            .status("SUCCESS")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .transactionCount(8L)
            .rejectedTransactionCount(2L)
            .build();

        when(fileService.findById(any())).thenReturn(fileDetailsResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "id": 1,
              "filename": "transactions.csv",
              "mimeType": "text/csv",
              "status": "SUCCESS",
              "uploadedAt": "2025-01-15T10:00:00",
              "transactionCount": 8,
              "rejectedTransactionCount": 2
            }
            """;

        mockMvc.perform(get("/files/1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));

        verify(fileService).findById(1L);
    }

    @Test
    void shouldDeleteFile() throws Exception {
        // Arrange

        // Act & Assert
        mockMvc.perform(delete("/files/1"))
            .andExpect(status().isNoContent());

        verify(fileService).delete(1L);
    }

}
