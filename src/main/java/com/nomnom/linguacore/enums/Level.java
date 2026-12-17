package com.nomnom.linguacore.enums;

// Mỗi trình độ thuộc đúng một ngôn ngữ → server chặn được cặp vô lý như EN + N5
public enum Level {
    A1(Language.EN), A2(Language.EN), B1(Language.EN), B2(Language.EN), C1(Language.EN), C2(Language.EN),
    N5(Language.JA), N4(Language.JA), N3(Language.JA), N2(Language.JA), N1(Language.JA);

    private final Language language;

    Level(Language language) { this.language = language; }

    public Language getLanguage() { return language; }
}