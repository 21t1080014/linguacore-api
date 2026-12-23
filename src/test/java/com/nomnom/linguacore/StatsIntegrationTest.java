package com.nomnom.linguacore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class StatsIntegrationTest extends IntegrationTestBase {
    @Autowired
    private JdbcTemplate jdbc;   // ghi thẳng vào DB, vì API không cho tạo lượt ôn trong quá khứ

    private ResultActions postJson(String token, String url, String json) throws Exception {
        return mockMvc.perform(post(url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions getStats(String token) throws Exception {
        return mockMvc.perform(get("/api/stats/overview").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    private long idTrongKetQua(ResultActions ketQua) throws Exception {
        String body = ketQua.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private long taoDeck(String token, String lang) throws Exception {
        return idTrongKetQua(postJson(token, "/api/decks", """
                {"name":"Deck %s","targetLang":"%s"}
                """.formatted(lang, lang)));
    }

    private long taoThe(String token, long deckId, String front) throws Exception {
        return idTrongKetQua(postJson(token, "/api/decks/" + deckId + "/cards", """
                {"front":"%s","back":"nghia","pos":"noun"}
                """.formatted(front)));
    }

    @Test
    void nguoiMoi_chuaCoGi() throws Exception {
        getStats(dangKyVaDangNhap("stats1@example.com"))
                .andExpect(jsonPath("$.streakDays").value(0))
                .andExpect(jsonPath("$.languages").isEmpty());
    }

    @Test
    void tachTheoNgonNgu_vaTinhNgayTheoGioVietNam() throws Exception {
        String token = dangKyVaDangNhap("stats2@example.com");
        long deckEn = taoDeck(token, "en");
        long hello = taoThe(token, deckEn, "hello");
        taoThe(token, deckEn, "bye");
        taoThe(token, taoDeck(token, "ja"), "neko");

        // Hôm nay ôn 1 thẻ tiếng Anh
        postJson(token, "/api/reviews", """
                {"cardId":%d,"mode":"FLASHCARD","grade":4}
                """.formatted(hello)).andExpect(status().isOk());

        // Thêm một lượt ôn lúc 6h sáng HÔM QUA giờ Việt Nam (theo UTC lúc đó vẫn là ngày hôm kia)
        ZoneId vietNam = ZoneId.of("Asia/Ho_Chi_Minh");
        jdbc.update("insert into review_logs (card_id, grade, mode, reviewed_at) values (?, 4, 'FLASHCARD', ?)",
                hello, Timestamp.from(LocalDate.now(vietNam).minusDays(1).atTime(6, 0).atZone(vietNam).toInstant()));

        getStats(token)
                .andExpect(jsonPath("$.streakDays").value(2))
                .andExpect(jsonPath("$.languages.length()").value(2))
                .andExpect(jsonPath("$.languages[0].lang").value("en"))
                .andExpect(jsonPath("$.languages[0].totalCards").value(2))
                .andExpect(jsonPath("$.languages[0].learnedCards").value(1))
                .andExpect(jsonPath("$.languages[0].dueCards").value(1))      // "bye" chưa ôn nên còn đến hạn
                .andExpect(jsonPath("$.languages[0].streakDays").value(2))
                .andExpect(jsonPath("$.languages[1].lang").value("ja"))
                .andExpect(jsonPath("$.languages[1].learnedCards").value(0))
                .andExpect(jsonPath("$.languages[1].streakDays").value(0));

        // Người khác không thấy số liệu này
        getStats(dangKyVaDangNhap("stats3@example.com"))
                .andExpect(jsonPath("$.languages").isEmpty());
    }

    @Test
    void khongCoToken_bi401() throws Exception {
        mockMvc.perform(get("/api/stats/overview")).andExpect(status().isUnauthorized());
    }
}