package com.example.enurgendemo.measurements;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/*
 * Entity representing an uploaded CSV file of measurement data.
 * The Upload entity tracks the time of import, the source filename,
 * the number of successfully processed measurements, and number of errors encountered.
 */
@Entity
@Getter
@ToString
@NoArgsConstructor
public class Upload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant importStartTime;

    private Instant importEndTime;

    private Integer successCount;

    private Integer errorCount;

    private String source;

    @OneToMany(mappedBy = "upload", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Measurement> measurements = new ArrayList<>();

    public Upload(String source) {
        this.importStartTime = Instant.now();
        this.source = source;
        this.successCount = 0;
        this.errorCount = 0;
    }

    public void addMeasurement(Measurement measurement) {
        this.measurements.add(measurement);
    }

    public void completeImport() {
        this.importEndTime = Instant.now();
        this.successCount = (int) measurements.stream().count();
    }

    public void increaseError() {
        this.errorCount++;
    }
}
