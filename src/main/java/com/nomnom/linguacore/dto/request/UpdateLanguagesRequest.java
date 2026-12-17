package com.nomnom.linguacore.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nomnom.linguacore.enums.Goal;
import com.nomnom.linguacore.enums.Language;
import com.nomnom.linguacore.enums.Level;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateLanguagesRequest(
        @NotNull @Size(min = 1, max = 2) List<@NotNull @Valid LanguageItem> languages) {

    public record LanguageItem(@NotNull Language lang, @NotNull Level level, @NotNull Goal goal) {
        @JsonIgnore
        @AssertTrue(message = "Trình độ không thuộc ngôn ngữ đã chọn")
        public boolean isLevelMatchesLang() {
            return lang == null || level == null || level.getLanguage() == lang;   // thiếu trường thì để @NotNull báo
        }

        @JsonIgnore
        @AssertTrue(message = "Mục tiêu không phù hợp với ngôn ngữ đã chọn")
        public boolean isGoalMatchesLang() {
            return lang == null || goal == null || goal.supports(lang);
        }
    }

    @JsonIgnore
    @AssertTrue(message = "Mỗi ngôn ngữ chỉ khai báo một lần")
    public boolean isLangsDistinct() {
        return languages == null || languages.stream().map(LanguageItem::lang).distinct().count() == languages.size();
    }
}