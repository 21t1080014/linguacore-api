package com.nomnom.linguacore.service;

import com.nomnom.linguacore.dto.response.StatsOverviewResponse;
import com.nomnom.linguacore.dto.response.StatsOverviewResponse.LanguageStats;
import com.nomnom.linguacore.repository.ReviewLogRepository;
import com.nomnom.linguacore.repository.ReviewLogRepository.StudyDay;
import com.nomnom.linguacore.repository.ReviewStateRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StatsService {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ReviewStateRepository reviewStateRepository;
    private final ReviewLogRepository reviewLogRepository;

    public StatsService(ReviewStateRepository reviewStateRepository, ReviewLogRepository reviewLogRepository) {
        this.reviewStateRepository = reviewStateRepository;
        this.reviewLogRepository = reviewLogRepository;
    }

    @Transactional(readOnly = true)
    public StatsOverviewResponse getOverview() {
        // Hai truy vấn lọc thẳng theo email trong token → không cần tra bảng users trước
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        LocalDate today = LocalDate.now(ZONE);

        List<StudyDay> studyDays = reviewLogRepository.findStudyDays(email, ZONE.getId());
        Set<LocalDate> allDays = studyDays.stream().map(StudyDay::getStudyDate).collect(Collectors.toSet());
        Map<String, Set<LocalDate>> daysByLang = studyDays.stream().collect(Collectors.groupingBy(
                StudyDay::getLang, Collectors.mapping(StudyDay::getStudyDate, Collectors.toSet())));

        List<LanguageStats> languages = reviewStateRepository.countCardsByLanguage(email, today).stream()
                .map(c -> new LanguageStats(c.getLang(), c.getTotalCards(), c.getLearnedCards(), c.getDueCards(),
                        streak(daysByLang.getOrDefault(c.getLang(), Set.of()), today)))
                .toList();
        return new StatsOverviewResponse(streak(allDays, today), languages);
    }

    // Hôm nay chưa ôn thì đếm từ hôm qua. Không private để unit test gọi được, không cần Spring.
    static int streak(Set<LocalDate> days, LocalDate today) {
        LocalDate day = days.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (days.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }
}