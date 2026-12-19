package com.resumebuilder.dto.response;

public class AiResponse {

    private String content;

    public AiResponse() {
    }

    public AiResponse(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
