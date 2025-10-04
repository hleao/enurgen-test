package com.example.enurgendemo.measurements;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(collectionResourceRel = "measurement", path = "measurement")
public interface MeasurementRepository extends PagingAndSortingRepository<Measurement, Long>,
    CrudRepository<Measurement, Long> {
 
    Page<Measurement> findByMeasurementImportId(Long importId, Pageable pageable);
}
