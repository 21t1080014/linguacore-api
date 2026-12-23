package com.nomnom.linguacore;


import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;


import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class DeckIntegrationTest extends IntegrationTestBase {
    @Test
    void dangKy_roi_dangNhap_nhanDuocToken() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "email", "test1@example.com",
                "password", "matkhau123",
                "displayName", "Test User"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test1@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());   // hash KHÔNG được lộ
    }

    @Test
    void luongDayDu_dangKy_dangNhap_taoDeck() throws Exception {
        String token = dangKyVaDangNhap("test2@example.com");

        mockMvc.perform(post("/api/decks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "N5 Test", "targetLang", "ja"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("N5 Test"));
    }

    @Test
    void khongCoToken_thiBiChan() throws Exception {
        // gọi GET /api/decks mà KHÔNG có header Authorization → chưa xác thực → 401
        mockMvc.perform(get("/api/decks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userA_khongThayDeckCuaUserB() throws Exception {
        String tokenA = dangKyVaDangNhap("userA@example.com");
        String tokenB = dangKyVaDangNhap("userB@example.com");   // email KHÁC userA

        // userA tạo một deck, giữ lại id
        String deckA = mockMvc.perform(post("/api/decks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "N5 Test", "targetLang", "ja"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long deckIdA = objectMapper.readTree(deckA).get("id").asLong();

        // userB liệt kê deck: không thấy deck của A
        mockMvc.perform(get("/api/decks").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // userB gọi thẳng id deck của A: 404, không phải 403 → không lộ deck có tồn tại
        mockMvc.perform(get("/api/decks/" + deckIdA).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }
}