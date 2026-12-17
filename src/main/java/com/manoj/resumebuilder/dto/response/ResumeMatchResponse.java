package com.manoj.resumebuilder.dto.response;

import java.util.List;

public class ResumeMatchResponse {

    private int matchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> suggestions;
    private String summary;

    public ResumeMatchResponse(
            int matchScore,
            List<String> matchedSkills,
            List<String> missingSkills,
            List<String> suggestions,
            String summary) {

        this.matchScore = matchScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.suggestions = suggestions;
        this.summary = summary;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public String getSummary() {
        return summary;
    }
}