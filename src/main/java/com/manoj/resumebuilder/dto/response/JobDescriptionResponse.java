package com.manoj.resumebuilder.dto.response;

import java.time.LocalDateTime;

public class JobDescriptionResponse {

    private Long id;
    private String title;
    private String company;
    private String description;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public JobDescriptionResponse() {
    }

    public JobDescriptionResponse(Long id, String title, String company,
                                  String description, String location,
                                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.description = description;
        this.location = location;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
