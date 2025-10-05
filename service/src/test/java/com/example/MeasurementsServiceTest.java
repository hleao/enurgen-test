package com.example;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import com.example.enurgendemo.measurements.Measurement;
import com.example.enurgendemo.measurements.Upload;
import com.example.enurgendemo.measurements.UploadCsvParser;
import com.example.enurgendemo.measurements.UploadCsvParser.ParsedMeasurement;
import com.example.enurgendemo.measurements.UploadsRepository;
import com.example.enurgendemo.measurements.UploadsService;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class MeasurementsServiceTest {

    @Mock
    private UploadsRepository uploadsRepository;

    @Mock
    private UploadCsvParser parser;

    @InjectMocks
    private UploadsService sut; // System Under Test

    @Test
    void importMeasurements_shouldSaveUploadWithMeasurements() throws Exception {
        // GIVEN
        // Mock CSV file
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "file.csv",
            "text/csv",
            "ts,measure_a,measure_b\n2025-05-01 13:30:00,123.123456789012,456".getBytes()
        );

        // Mock parser to call onRow consumer with a valid ParsedMeasurement
        doAnswer(invocation -> {
            Consumer<ParsedMeasurement> onRow = invocation.getArgument(1);
            onRow.accept(new ParsedMeasurement(
                Instant.parse("2025-10-05T10:00:00Z"),
                "measure_a",
                BigDecimal.valueOf(123.123456789012)
            ));
            onRow.accept(new ParsedMeasurement(
                Instant.parse("2025-10-05T10:00:00Z"),
                "measure_b",
                BigDecimal.valueOf(456)
            ));
            return null;
        }).when(parser).parse(any(InputStream.class), any(), any());

        // WHEN
        // Process upload of CSV file
        Upload result = sut.processUpload(file);

        // THEN
        // Assert upload record
        assertEquals("file.csv", result.getSource());
        assertEquals(2, result.getMeasurements().size());
        assertEquals(0, result.getErrorCount());

        // Assert measurement 1 record
        Measurement m = result.getMeasurements().get(0);
        assertEquals(Instant.parse("2025-10-05T10:00:00Z"), m.getTimestamp());
        assertEquals("measure_a", m.getMeasure());
        assertEquals(BigDecimal.valueOf(123.123456789012), m.getValue()); 

        // Assert measurement 2 record
        m = result.getMeasurements().get(1);
        assertEquals(Instant.parse("2025-10-05T10:00:00Z"), m.getTimestamp());
        assertEquals("measure_b", m.getMeasure());
        assertEquals(BigDecimal.valueOf(456), m.getValue()); 
        
        // Assert saved to database
        verify(uploadsRepository, times(1)).save(result);
    }

    @Test
    void importMeasurements_shouldRejectNonCsvFile() {
        // GIVEN
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "file.txt",
            "text/plain",
            "data".getBytes()
        );

        // WHEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> sut.processUpload(file));

        // THEN
        assertEquals("Only CSV files are accepted.", ex.getMessage());
    }
}
