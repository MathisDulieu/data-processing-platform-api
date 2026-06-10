package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.file.FileDetailsResponse;
import com.dataprocessing.api.dto.file.FileResponse;
import com.dataprocessing.api.dto.file.FileUploadResponse;
import com.dataprocessing.api.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> upload(@RequestParam("file") final MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(fileService.upload(file));
    }

    @GetMapping
    public ResponseEntity<List<FileResponse>> findAll() {
        return ResponseEntity.ok(fileService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileDetailsResponse> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(fileService.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable final Long id) {
        fileService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
