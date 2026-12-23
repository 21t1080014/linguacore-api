package com.nomnom.linguacore.service;

import com.nomnom.linguacore.dto.request.UpdateLanguagesRequest;
import com.nomnom.linguacore.dto.response.ProfileResponse;
import com.nomnom.linguacore.entity.User;
import com.nomnom.linguacore.entity.UserLanguage;
import com.nomnom.linguacore.exception.UnauthorizedException;
import com.nomnom.linguacore.repository.UserLanguageRepository;
import com.nomnom.linguacore.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfileService {
    private final UserService userService;
    private final UserLanguageRepository userLanguageRepository;

    public ProfileService(UserService userService, UserLanguageRepository userLanguageRepository) {
        this.userService = userService;
        this.userLanguageRepository = userLanguageRepository;
    }

    @Transactional(readOnly = true)   // chỉ đọc: Hibernate bỏ qua bước so sánh tìm thay đổi lúc kết thúc
    public ProfileResponse getProfile() {
        User user = userService.getCurrentUser();
        return toResponse(user, userLanguageRepository.findByUserIdOrderByIdAsc(user.getId()));
    }

    // PUT thay toàn bộ danh sách: xoá cũ rồi ghi mới, trong MỘT transaction → lỗi giữa chừng thì danh sách cũ còn nguyên
    @Transactional
    public ProfileResponse updateLanguages(UpdateLanguagesRequest request) {
        User user = userService.getCurrentUser();
        userLanguageRepository.bulkDeleteByUserId(user.getId());
        List<UserLanguage> saved = userLanguageRepository.saveAll(request.languages().stream()
                .map(l -> new UserLanguage(user, l.lang(), l.level(), l.goal()))
                .toList());
        user.setLearningMode(saved.size() == 1 ? "single" : "dual");   // server tự suy ra; dirty checking tự UPDATE users
        return toResponse(user, saved);
    }

    private static ProfileResponse toResponse(User user, List<UserLanguage> languages) {
        return new ProfileResponse(user.getEmail(), user.getDisplayName(), user.getNativeLang(), user.getLearningMode(),
                languages.stream()
                        .map(l -> new ProfileResponse.LanguageResponse(l.getLang(), l.getLevel(), l.getGoal()))
                        .toList());
    }
}