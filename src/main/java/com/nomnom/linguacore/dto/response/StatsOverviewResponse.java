package com.nomnom.linguacore.dto.response;

import java.util.List;

public record StatsOverviewResponse(int streakDays, List<LanguageStats> languages) {
    public record LanguageStats(String lang, long totalCards, long learnedCards, long dueCards, int streakDays) {}
}