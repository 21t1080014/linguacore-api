package com.nomnom.linguacore.enums;

public enum Goal {
    TOEIC(Language.EN), IELTS(Language.EN), JLPT(Language.JA), COMMUNICATION(null);

    private final Language language;   // null: dùng được cho mọi ngôn ngữ

    Goal(Language language) { this.language = language; }

    public boolean supports(Language lang) { return language == null || language == lang; }
}