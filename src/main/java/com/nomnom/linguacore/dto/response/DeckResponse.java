package com.nomnom.linguacore.dto.response;

import java.time.Instant;

public class DeckResponse {
    private Long id;
    private String name;
    private String targetLang;
    private String description;
    private Instant createdAt;

    public DeckResponse(Long id, String name, String tagertLang, String description, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.targetLang = tagertLang;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTargetLang() {
        return targetLang;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
