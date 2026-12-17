package com.nomnom.linguacore.dto.response;

import com.nomnom.linguacore.enums.Goal;
import com.nomnom.linguacore.enums.Language;
import com.nomnom.linguacore.enums.Level;

import java.util.List;

public record ProfileResponse(String email, String displayName, String nativeLang, String learningMode,
                              List<LanguageResponse> languages) {

    public record LanguageResponse(Language lang, Level level, Goal goal) {}
}