package com.nomnom.linguacore.repository;

import com.nomnom.linguacore.entity.ReviewLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReviewLogRepository extends JpaRepository<ReviewLog, Long> {
    @Modifying   // câu thay đổi dữ liệu, không phải SELECT
    @Query("delete from ReviewLog l where l.card.id = :cardId")   // 1 câu SQL xoá mọi dòng, không nạp từng dòng lên
    void bulkDeleteByCardId(@Param("cardId") Long cardId);
    @Modifying
    @Query("delete from ReviewLog l where l.card.id in (select c.id from Card c where c.deck.id = :deckId)")
    void bulkDeleteByDeckId(@Param("deckId") Long deckId);
    interface StudyDay {
        String getLang();
        LocalDate getStudyDate();
    }

    // reviewed_at đổi sang giờ :zone rồi mới lấy ngày → ôn lúc 6h sáng không bị tính vào hôm trước
    @Query(nativeQuery = true, value = """
        select distinct d.target_lang as lang, cast(l.reviewed_at at time zone :zone as date) as studyDate
        from review_logs l
        join cards c on c.id = l.card_id
        join decks d on d.id = c.deck_id
        join users u on u.id = d.user_id
        where u.email = :email
        """)
    List<StudyDay> findStudyDays(@Param("email") String email, @Param("zone") String zone);
}