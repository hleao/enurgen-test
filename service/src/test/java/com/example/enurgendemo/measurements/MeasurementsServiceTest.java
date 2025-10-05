package com.example.enurgendemo.measurements;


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

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.example.enurgendemo.measurements.UploadCsvParser.ParsedMeasurement;

@ExtendWith(MockitoExtension.class)
class MeasurementsServiceTest {

    @Mock
    private UploadsRepository uploadsRepository;

    @Mock
    private UploadCsvParser parser;

    @InjectMocks
    private UploadsService sut; // System Under Test

    @BeforeAll
    static void setup() {
        System.setProperty("logging.level.root", "DEBUG");
    }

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
