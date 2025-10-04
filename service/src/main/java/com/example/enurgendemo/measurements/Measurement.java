package com.example.enurgendemo.measurements;

import java.time.Instant;

import com.example.enurgendemo.measurements.imports.MeasurementImport;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@ToString
public class Measurement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private Instant timestamp;

    @Setter
    private String measure;

    @Setter
    @ManyToOne
    private MeasurementImport measurementImport;

    @Setter
    // Scaled by 10ˆ12, otherwise it wont fit in SQLites REAL type precision
    private Long value;
}
