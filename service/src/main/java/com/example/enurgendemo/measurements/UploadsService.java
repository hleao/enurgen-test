package com.example.enurgendemo.measurements;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.opencsv.exceptions.CsvValidationException;

import lombok.extern.slf4j.Slf4j;

/**
 * Service for processing measurement uploads.
 * <p>
 * This service handles the validation and processing of uploaded CSV files
 * containing measurement data. It ensures that files are only processed once
 * based on their filename, parses the CSV content, and stores the resulting
 * measurements in the database.
 */
@Service
@Slf4j
public class UploadsService {

    private final UploadsRepository uploadsRepository;
    private final UploadCsvParser uploadCsvParser;

    @Autowired
    public UploadsService(
            UploadsRepository uploadsRepository,
            UploadCsvParser uploadCsvParser) {
        this.uploadsRepository = uploadsRepository;
        this.uploadCsvParser = uploadCsvParser;
    }

    /**
     * Processes an uploaded CSV file containing measurements.
     * Validates the file name, checks for duplicates, parses the CSV content,
     * and stores the measurements in the database.
     * 
     * @param file
     * @return
     * @throws IOException
     * @throws CsvValidationException
     */
    public Upload processUpload(MultipartFile file) throws IOException, CsvValidationException {
        String fileName = file.getOriginalFilename();
        validateFileName(fileName);

        Upload upload = new Upload(fileName);

        uploadCsvParser.parse(file.getInputStream(), 
            parsedMeasurement -> upload.addMeasurement(Measurement.fromParsed(parsedMeasurement)), 
            error -> upload.increaseError());

        upload.completeImport();
        uploadsRepository.save(upload);

        return upload;
    }

    private void validateFileName(String fileName) {
        if (fileName == null) {
            throw new IllegalArgumentException("Missing file name.");
        }

        if (!fileName.endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files are accepted.");
        }

        List<Upload> existingImportBySource = uploadsRepository.findAllBySource(fileName);

        if (!existingImportBySource.isEmpty()) {
            throw new IllegalArgumentException(
                    "File " + fileName + " has already been imported.");
        }
    }
}
