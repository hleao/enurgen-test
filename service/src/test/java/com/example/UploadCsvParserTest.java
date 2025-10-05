package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.example.enurgendemo.measurements.UploadCsvParser;
import com.example.enurgendemo.measurements.UploadCsvParser.ParsedMeasurement;

class UploadCsvParserTest {

    private final UploadCsvParser parser = new UploadCsvParser();

    @Test
    void parse_shouldCallRowAndErrorCallbacks() throws Exception {
        // GIVEN
        String csv = "ts,measure_a,measure_b\n" +
                     "2025-06-01 04:53:00,123.123456789012,1234\n";
        ByteArrayInputStream input = new ByteArrayInputStream(csv.getBytes());

        List<ParsedMeasurement> parsedRows = new ArrayList<>();
        AtomicInteger errorCount = new AtomicInteger(0);

        // WHEN
        parser.parse(input, parsedRows::add, e -> { 
            errorCount.incrementAndGet(); 
        });

        // THEN
        // Asser parser measurements count
        assertEquals(0, errorCount.get());
        assertEquals(2, parsedRows.size());
        
        // Assert first measurement
        ParsedMeasurement parsedMeasurement = parsedRows.get(0);
        assertEquals("measure_a", parsedMeasurement.measure());
        assertEquals(Instant.parse("2025-06-01T04:53:00Z"), parsedMeasurement.timestamp());
        assertEquals(BigDecimal.valueOf(123.123456789012), parsedMeasurement.value());

        // Assert second measurement
        parsedMeasurement = parsedRows.get(1);
        assertEquals("measure_b", parsedMeasurement.measure());
        assertEquals(Instant.parse("2025-06-01T04:53:00Z"), parsedMeasurement.timestamp());
        assertEquals(BigDecimal.valueOf(1234), parsedMeasurement.value());
    }
}
