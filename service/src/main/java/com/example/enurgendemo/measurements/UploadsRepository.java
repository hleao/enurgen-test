package com.example.enurgendemo.measurements;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * Repository for managing {@link Upload} entities.
 * <p>
 * This repository provides CRUD operations for {@link Upload} entities. 
 * This repository also exposes a RESTful API endpoint for accessing uploads.
 * The endpoint is accessible at <b>/uploads</b>.
 */
@CrossOrigin("*")
@RepositoryRestResource(collectionResourceRel = "uploads", path = "uploads")
public interface UploadsRepository extends PagingAndSortingRepository<Upload, Long>,
    CrudRepository<Upload, Long> {

    List<Upload> findAllBySource(String source);
    
}
