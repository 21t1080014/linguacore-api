package com.nomnom.linguacore.repository;

import com.nomnom.linguacore.entity.ReviewState;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReviewStateRepository extends JpaRepository<ReviewState,Long> {
    @EntityGraph(attributePaths = "card")
    List<ReviewState> findByDueDateLessThanEqualAndCardDeckUserId(LocalDate date, Long userId);

    @EntityGraph(attributePaths = "card")
    Optional<ReviewState> findByCardIdAndCardDeckUserId(Long cardId, Long userId);
    @Modifying
    @Query("delete from ReviewState s where s.card.id = :cardId")
    void bulkDeleteByCardId(@Param("cardId") Long cardId);
    @Modifying
    @Query("delete from ReviewState s where s.card.id in (select c.id from Card c where c.deck.id = :deckId)")
    void bulkDeleteByDeckId(@Param("deckId") Long deckId);
    interface CardCounts {
        String getLang();
        long getTotalCards();
        long getLearnedCards();
        long getDueCards();
    }

    @Query("""
        select d.targetLang as lang, count(s) as totalCards,
               count(case when s.intervalDays > 0 then 1 end) as learnedCards,
               count(case when s.dueDate <= :today then 1 end) as dueCards
        from ReviewState s join s.card c join c.deck d
        where d.user.email = :email
        group by d.targetLang order by d.targetLang
        """)
    List<CardCounts> countCardsByLanguage(@Param("email") String email, @Param("today") LocalDate today);
}
