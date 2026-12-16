
package com.manoj.resumebuilder.service.impl;

import com.manoj.resumebuilder.dto.request.ResumeRequest;
import com.manoj.resumebuilder.dto.response.ResumeResponse;
import com.manoj.resumebuilder.entity.Resume;
import com.manoj.resumebuilder.entity.User;
import com.manoj.resumebuilder.exception.ResourceNotFoundException;
import com.manoj.resumebuilder.repository.ResumeRepository;
import com.manoj.resumebuilder.repository.UserRepository;
import com.manoj.resumebuilder.service.ResumeService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository repository;
    private final UserRepository userRepository;

    public ResumeServiceImpl(
            ResumeRepository repository,
            UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public ResumeResponse saveResume(ResumeRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Resume resume = toEntity(new Resume(), request);
        resume.setUser(user);

        return toResponse(repository.save(resume));
    }

    @Override
    public ResumeResponse getResumeById(Long id, String email) {

        Resume resume = repository.findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Resume not found"));

        return toResponse(resume);
    }

    @Override
    public Page<ResumeResponse> getResumes(
            String keyword,
            String email,
            Pageable pageable) {

        Page<Resume> resumes = StringUtils.hasText(keyword)
                ? repository.searchByUser(keyword.trim(), email, pageable)
                : repository.findAllByUserEmail(email, pageable);

        return resumes.map(this::toResponse);
    }

    @Override
    public ResumeResponse updateResume(
            Long id,
            ResumeRequest request,
            String email) {

        Resume resume = repository.findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Resume not found"));

        toEntity(resume, request);

        return toResponse(repository.save(resume));
    }

    @Override
    public void deleteResume(Long id, String email) {

        Resume resume = repository.findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Resume not found"));

        repository.delete(resume);
    }

    private Resume toEntity(Resume resume, ResumeRequest request) {

        resume.setName(request.getName());
        resume.setEmail(request.getEmail());
        resume.setPhone(request.getPhone());
        resume.setSkills(request.getSkills());
        resume.setEducation(request.getEducation());
        resume.setExperience(request.getExperience());
        resume.setProjects(request.getProjects());
        resume.setGeneratedResume(request.getGeneratedResume());

        return resume;
    }

    private ResumeResponse toResponse(Resume resume) {

        return new ResumeResponse(
                resume.getId(),
                resume.getName(),
                resume.getEmail(),
                resume.getPhone(),
                resume.getEducation(),
                resume.getSkills(),
                resume.getExperience(),
                resume.getProjects(),
                resume.getGeneratedResume()
        );
    }
}
