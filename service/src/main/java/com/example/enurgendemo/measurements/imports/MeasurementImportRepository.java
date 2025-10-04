package com.example.enurgendemo.measurements.imports;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin("*")
@RepositoryRestResource(collectionResourceRel = "imports", path = "imports")
public interface MeasurementImportRepository extends PagingAndSortingRepository<MeasurementImport, Long>,
    CrudRepository<MeasurementImport, Long> {

    Optional<MeasurementImport> findBySource(String source);
    
}
