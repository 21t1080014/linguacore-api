package com.nomnom.linguacore.entity;

import com.nomnom.linguacore.enums.Goal;
import com.nomnom.linguacore.enums.Language;
import com.nomnom.linguacore.enums.Level;
import jakarta.persistence.*;

@Entity
@Table(name = "user_languages",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "lang"}))   // mỗi người mỗi ngôn ngữ một dòng (SAD 6.2)
public class UserLanguage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)   // lưu chữ "EN", không lưu số thứ tự
    @Column(length = 5, nullable = false)
    private Language lang;

    @Enumerated(EnumType.STRING)
    @Column(length = 12, nullable = false)
    private Level level;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Goal goal;

    protected UserLanguage() {}   // JPA cần constructor rỗng; protected để code khác không tạo đối tượng thiếu dữ liệu

    public UserLanguage(User user, Language lang, Level level, Goal goal) {
        this.user = user;
        this.lang = lang;
        this.level = level;
        this.goal = goal;
    }

    public Language getLang() { return lang; }
    public Level getLevel() { return level; }
    public Goal getGoal() { return goal; }
}