package com.example.enurgendemo.measurements;

import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.RepositoryRestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.opencsv.exceptions.CsvValidationException;

import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for handling measurement uploads.
 * <p>
 * This controller provides an endpoint to upload CSV files containing
 * timestamped measurement data. It validates the file, processes its content,
 * and stores the measurements in the database.
 */
@Slf4j
@RepositoryRestController(path = "/uploads")
@CrossOrigin("*")
public class UploadsController {

    private final UploadsService uploadsService;

    @Autowired
    public UploadsController(
            UploadsService uploadsService) {
        this.uploadsService = uploadsService;
    }

    @PostMapping()
    public ResponseEntity<?> processUpload(@RequestParam("file") MultipartFile file)
            throws IOException, CsvValidationException {
        try {
            log.info("Processing upload: {}", file.getOriginalFilename());
            Upload upload = uploadsService.processUpload(file);
            log.info("Upload processed: {}, processed {} measurements, {} errors",
                    file.getOriginalFilename(),
                    + upload.getSuccessCount(),
                    + upload.getErrorCount());

            return ResponseEntity.ok(upload);
        } catch (IllegalArgumentException e) {
            log.info("Error processing upload file {}: {}",
                    file.getOriginalFilename(),
                    e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
