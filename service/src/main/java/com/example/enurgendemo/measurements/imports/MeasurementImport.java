package com.example.enurgendemo.measurements.imports;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@ToString
public class MeasurementImport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private Instant importStartTime;

    @Setter
    private Instant importEndTime;

    @Setter
    private Integer successCount;

    @Setter
    private Integer errorCount;

    @Setter
    private String source;

    public MeasurementImport() {
        this.importStartTime = Instant.now();
    }
}
