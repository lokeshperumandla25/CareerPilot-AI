
package com.manoj.resumebuilder.repository;

import com.manoj.resumebuilder.entity.UploadedResume;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UploadedResumeRepository
        extends JpaRepository<UploadedResume, Long> {

    Optional<UploadedResume> findByIdAndUserEmail(
            Long id,
            String email
    );

    Page<UploadedResume> findAllByUserEmail(
            String email,
            Pageable pageable
    );
}
