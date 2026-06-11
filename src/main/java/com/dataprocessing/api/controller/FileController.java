package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.file.FileDetailsResponse;
import com.dataprocessing.api.dto.file.FileResponse;
import com.dataprocessing.api.dto.file.FileUploadResponse;
import com.dataprocessing.api.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@Tag(
    name = "Files",
    description = "File upload and management operations"
)
public class FileController {

    private final FileService fileService;

    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
        summary = "Upload file",
        description = "Uploads a CSV or JSON file and stores it in PostgreSQL with status PENDING."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "File uploaded successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid file or unsupported file type"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<FileUploadResponse> upload(@RequestParam("file") final MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(fileService.upload(file));
    }

    @GetMapping
    @Operation(
        summary = "List files",
        description = "Returns all uploaded files ordered by upload date."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Files retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<FileResponse>> findAll() {
        return ResponseEntity.ok(fileService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get file details",
        description = "Returns detailed information about a specific uploaded file."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "File details retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "File not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<FileDetailsResponse> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(fileService.findById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete file",
        description = "Deletes a file when its status is PENDING or FAILED."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "File deleted successfully"),
        @ApiResponse(responseCode = "400", description = "File cannot be deleted with its current status"),
        @ApiResponse(responseCode = "404", description = "File not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> delete(@PathVariable final Long id) {
        fileService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
