package com.manoj.resumebuilder.service.impl;

import com.manoj.resumebuilder.dto.request.JobDescriptionRequest;
import com.manoj.resumebuilder.dto.response.JobDescriptionResponse;
import com.manoj.resumebuilder.entity.JobDescription;
import com.manoj.resumebuilder.entity.User;
import com.manoj.resumebuilder.exception.ResourceNotFoundException;
import com.manoj.resumebuilder.repository.JobDescriptionRepository;
import com.manoj.resumebuilder.repository.UserRepository;
import com.manoj.resumebuilder.service.JobDescriptionService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class JobDescriptionServiceImpl implements JobDescriptionService {

    private final JobDescriptionRepository repository;
    private final UserRepository userRepository;

    public JobDescriptionServiceImpl(
            JobDescriptionRepository repository,
            UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public JobDescriptionResponse createJobDescription(
            JobDescriptionRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        JobDescription jobDescription = toEntity(
                new JobDescription(), request);

        jobDescription.setUser(user);

        return toResponse(repository.save(jobDescription));
    }

    @Override
    public JobDescriptionResponse getJobDescription(Long id, String email) {

        JobDescription jobDescription = repository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job description not found"));

        return toResponse(jobDescription);
    }

    @Override
    public Page<JobDescriptionResponse> getJobDescriptions(
            String email, Pageable pageable) {

        return repository.findAllByUserEmail(email, pageable)
                .map(this::toResponse);
    }

    @Override
    public JobDescriptionResponse updateJobDescription(
            Long id, JobDescriptionRequest request, String email) {

        JobDescription jobDescription = repository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job description not found"));

        toEntity(jobDescription, request);

        return toResponse(repository.save(jobDescription));
    }

    @Override
    public void deleteJobDescription(Long id, String email) {

        JobDescription jobDescription = repository
                .findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job description not found"));

        repository.delete(jobDescription);
    }

    private JobDescription toEntity(
            JobDescription jobDescription,
            JobDescriptionRequest request) {

        jobDescription.setTitle(request.getTitle());
        jobDescription.setCompany(request.getCompany());
        jobDescription.setDescription(request.getDescription());
        jobDescription.setLocation(request.getLocation());

        return jobDescription;
    }

    private JobDescriptionResponse toResponse(
            JobDescription jobDescription) {

        return new JobDescriptionResponse(
                jobDescription.getId(),
                jobDescription.getTitle(),
                jobDescription.getCompany(),
                jobDescription.getDescription(),
                jobDescription.getLocation(),
                jobDescription.getCreatedAt(),
                jobDescription.getUpdatedAt()
        );
    }
}
