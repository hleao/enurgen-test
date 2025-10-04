package com.example.enurgendemo.measurements;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.enurgendemo.measurements.imports.MeasurementImport;
import com.example.enurgendemo.measurements.imports.MeasurementImportRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

@RestController
@RequestMapping("/measurements")
@CrossOrigin("*")
public class MeasurementsController {
    
    private static final long VALUE_SCALE = 1_000_000_000_000L;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Autowired
    private MeasurementRepository measurementRepository;

    @Autowired
    private MeasurementImportRepository measurementImportRepository;

    @PostMapping("/import")
    public ResponseEntity<?> importMeasurements(@RequestParam("file") MultipartFile file) 
        throws IOException, CsvValidationException {
        String importSource = file.getOriginalFilename();

        Optional<MeasurementImport> existingImportBySource = 
            measurementImportRepository.findBySource(importSource);

        if (existingImportBySource.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "File " + importSource + " already imported"));
        }    

        MeasurementImport measurementImport = new MeasurementImport();
        measurementImport.setSource(importSource);

        measurementImportRepository.save(measurementImport);

        List<Measurement> measurements = new ArrayList<>();
        int errors = 0;

        
        try (CSVReader csvReader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] line;
            
            // Read header
            line = csvReader.readNext();
            String[] measureNames = Arrays.copyOfRange(line, 1, line.length);

            while ((line = csvReader.readNext()) != null) {
                if (line.length < 2) {
                    System.out.println("Skipped line");
                    errors ++;
                    continue;
                }
                
                for (int n = 0; n < measureNames.length; n++) {
                    String measureName = measureNames[n];
                    Measurement measurement = new Measurement();

                    try {
                        LocalDateTime ldt = LocalDateTime.parse(line[0], formatter);

                        measurement.setTimestamp(ldt.toInstant(ZoneOffset.UTC)); 

                        measurement.setMeasure(measureName);
                        measurement.setMeasurementImport(measurementImport);

                        BigDecimal decimalValue = new BigDecimal(line[n+1]);
                        measurement.setValue(decimalValue.multiply(BigDecimal.valueOf(VALUE_SCALE))
                            .longValue());

                        measurements.add(measurement);
                        System.out.println("Added measurement: " + measurement);
                    } catch (Exception e) {
                        errors ++;
                    }
                };


            }
        }

        measurementRepository.saveAll(measurements);

        measurementImport.setImportEndTime(Instant.now());
        measurementImport.setSuccessCount(measurements.size());
        measurementImport.setErrorCount(errors);

        measurementImportRepository.save(measurementImport);

        return ResponseEntity.ok(measurementImport);    
    }
}
