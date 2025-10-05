package com.example.enurgendemo.measurements;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import lombok.extern.slf4j.Slf4j;

/**
 * Parses CSV files containing timestamped measurement data.
 * <p>
 * The expected CSV format:
 * <ul>
 * <li>The first row is a header, where the first column must be named
 * <b>"ts"</b> (timestamp), and the remaining columns are measurement
 * names.</li>
 * <li>Each subsequent row contains a timestamp (formatted as "yyyy-MM-dd
 * HH:mm:ss") followed by measurement values.</li>
 * </ul>
 * Example file A:
 * 
 * <pre>
 * | ts                  | measure_a | measure_b |
 * | :------------------ | :-------- | :-------- |
 * | 2025-05-01 13:30:00 | 123       | 456       |
 * | …                   | …         | ..        |
 * </pre>
 * 
 * Measurement values are scaled by 1,000,000,000,000 (multiplied by
 * 10<sup>12</sup>).
 */
@Slf4j
@Service
public class UploadCsvParser {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Parses the provided CSV input stream.
     * 
     * The parser validates the header, parses each data row, and for each
     * measurement value, calls the provided {@code onSuccess} consumer with a
     * {@link ParsedMeasurement} record.
     * If a row is invalid, the {@code onError} consumer is called with the
     * exception.
     * 
     * @param inputStream the input stream of the CSV file
     * @param onSuccess   a consumer that is called for each successfully parsed
     *                    measurement
     * @param onError     a consumer that is called for each error encountered
     *                    during parsing
     * @throws IOException
     * @throws CsvValidationException
     */
    public void parse(InputStream inputStream, Consumer<ParsedMeasurement> onSuccess, Consumer<Exception> onError)
            throws IOException, CsvValidationException {
        try (CSVReader csvReader = new CSVReader(new InputStreamReader(inputStream))) {

            // Read and validate CSV Header
            String[] line = csvReader.readNext();
            validateHeaderLine(line);

            // Exctract measure names from headear columns, skipping first column 'ts'
            String[] measureNames = Arrays.copyOfRange(line, 1, line.length);

            // Parse rest of CSV data with the measurements
            parseMeasurementList(csvReader, onSuccess, onError, measureNames);
        }

    }

    /**
     * Parses the CSV data lines, calling onSuccess for each parsed measurement, or
     * onError if a line is invalid.
     * 
     * @param csvReader
     * @param onSuccess
     * @param onError
     * @param measureNames
     * @throws CsvValidationException
     * @throws IOException
     */
    private void parseMeasurementList(CSVReader csvReader, Consumer<ParsedMeasurement> onSuccess,
            Consumer<Exception> onError, String[] measureNames) throws CsvValidationException, IOException {
        String[] line;
        while ((line = csvReader.readNext()) != null) {
            if (line.length < measureNames.length) {
                onError.accept(new IllegalArgumentException("CSV row is missing values"));
                continue;
            }

            try {
                LocalDateTime ldt = LocalDateTime.parse(line[0], formatter);
                // All timestamps are treated as UTC due to lack of timezone information
                Instant timestamp = ldt.toInstant(ZoneOffset.UTC);

                parseMeasurementLine(measureNames, line, timestamp, onSuccess);
            } catch (NumberFormatException | DateTimeParseException e) {
                log.debug("Error parsing CSV line: {}", line, e);
                onError.accept(e);
            }
        }
    }

    /**
     * Parses a single CSV data line, calling onSuccess for each parsed measurement.
     * 
     * @param measureNames
     * @param line
     * @param timestamp
     * @param onSuccess
     */
    private void parseMeasurementLine(String[] measureNames, String[] line, Instant timestamp,
            Consumer<ParsedMeasurement> onSuccess) {
        for (int n = 0; n < measureNames.length; n++) {
            String measureName = measureNames[n];
            BigDecimal decimalValue = new BigDecimal(line[n + 1]);

            ParsedMeasurement measurement = new ParsedMeasurement(timestamp, measureName, decimalValue);

            onSuccess.accept(measurement);
        }
    }

    /**
     * Validates the CSV header line.
     * <p>
     * The header is expected to have at least two columns:
     * <ul>
     * <li>The first column must be named <b>"ts"</b>, representing the timestamp
     * for each row.</li>
     * <li>All subsequent columns are treated as measurement names.</li>
     * </ul>
     * If the header does not meet these requirements, an
     * {@link IllegalArgumentException} is thrown.
     * </p>
     *
     * @param line the header line from the CSV file
     * @throws IllegalArgumentException if the header is invalid
     */
    private void validateHeaderLine(String[] line) {
        if (line == null || line.length < 2) {
            throw new IllegalArgumentException("CSV file must have at least one measurement column.");
        }

        if (!line[0].equals("ts")) {
            throw new IllegalArgumentException("CSV file must have a timestamp as the first column.");
        }
    }

    public record ParsedMeasurement(Instant timestamp, String measure, BigDecimal value) {
    }

}
