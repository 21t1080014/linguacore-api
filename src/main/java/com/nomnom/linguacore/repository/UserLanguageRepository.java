package com.nomnom.linguacore.repository;

import com.nomnom.linguacore.entity.UserLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserLanguageRepository extends JpaRepository<UserLanguage, Long> {
    List<UserLanguage> findByUserIdOrderByIdAsc(Long userId);   // trước: findByUserId
    List<UserLanguage> findByUserId(Long userId);

    @Modifying
    @Query("delete from UserLanguage ul where ul.user.id = :userId")   // 1 câu SQL, như bulkDelete của thẻ
    void bulkDeleteByUserId(@Param("userId") Long userId);
}