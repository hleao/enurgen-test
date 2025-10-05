package com.example.enurgendemo.measurements;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.enurgendemo.measurements.UploadCsvParser.ParsedMeasurement;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Entity representing a single measurement entry.
 * Contains a timestamp, measurement name, value and 
 * reference to the original uploaded file.
 */
@Entity
@ToString
@Getter
@NoArgsConstructor
public class Measurement {

    private static final BigDecimal VALUE_SCALE_FACTOR = BigDecimal.valueOf(1_000_000_000_000L);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant timestamp;

    private String measure;

    @ManyToOne
    private Upload upload;

    // Scaled by 10ˆ12, otherwise it wont fit in SQLites REAL type precision
    @Getter(AccessLevel.NONE)
    private Long value;

    public Measurement(Instant timestamp, String measure, long scaledValue) {
        this.timestamp = timestamp;
        this.measure = measure;
        this.value = scaledValue;
    }

    /**
     * Creates a Measurement entity from a ParsedMeasurement.
     * 
     * @param parsed
     * @return
     */
    public static Measurement fromParsed(ParsedMeasurement parsed) {
        long scaledValue = parsed.value()
                .multiply(VALUE_SCALE_FACTOR)
                .longValue();
        return new Measurement(parsed.timestamp(), parsed.measure(), scaledValue);
    }

    public BigDecimal getValue() {
        if (value == null) {
            return null;
        }

        return BigDecimal.valueOf(value).divide(VALUE_SCALE_FACTOR);
    }
}
