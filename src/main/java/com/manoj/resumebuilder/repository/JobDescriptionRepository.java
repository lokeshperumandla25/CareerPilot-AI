package com.manoj.resumebuilder.repository;

import com.manoj.resumebuilder.entity.JobDescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobDescriptionRepository extends JpaRepository<JobDescription, Long> {

    Optional<JobDescription> findByIdAndUserEmail(Long id, String email);

    Page<JobDescription> findAllByUserEmail(String email, Pageable pageable);
}
