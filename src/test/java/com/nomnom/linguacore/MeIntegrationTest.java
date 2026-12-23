package com.nomnom.linguacore;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class MeIntegrationTest extends IntegrationTestBase {

    // JSON của 2 ngôn ngữ, dùng ở nhiều test.
    // """...""" là text block (Java 15+): chuỗi nhiều dòng, không phải thoát dấu ".
    private static final String HAI_NGON_NGU = """
            {"languages":[
              {"lang":"EN","level":"B2","goal":"IELTS"},
              {"lang":"JA","level":"N5","goal":"JLPT"}
            ]}
            """;

    // 3 test cùng gửi PUT với token → gom vào một hàm, mỗi test chỉ còn 1 dòng gọi.
    // Trả về ResultActions để test tự gắn tiếp các .andExpect(...) của riêng nó.
    private ResultActions putLanguages(String token, String json) throws Exception {
        return mockMvc.perform(put("/api/me/languages")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void nguoiMoi_chuaKhaiBaoNgonNgu() throws Exception {
        String token = dangKyVaDangNhap("me1@example.com");

        mockMvc.perform(get("/api/me/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nativeLang").value("vi"))           // mặc định trong User.java
                .andExpect(jsonPath("$.learningMode").value(nullValue()))  // chưa onboarding
                .andExpect(jsonPath("$.languages").isEmpty())
                .andExpect(jsonPath("$.id").doesNotExist())                // không lộ trường nội bộ
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void khaiBaoHaiNgonNgu_thanhDual_vaGiuThuTu() throws Exception {
        String token = dangKyVaDangNhap("me2@example.com");

        putLanguages(token, HAI_NGON_NGU)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.learningMode").value("dual"));      // server tự suy ra từ số ngôn ngữ

        // GET là lần đọc MỚI từ DB → chứng minh đã lưu thật và đúng thứ tự đã gửi (ORDER BY id)
        mockMvc.perform(get("/api/me/profile").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.languages[0].lang").value("EN"))
                .andExpect(jsonPath("$.languages[1].lang").value("JA"));
    }

    @Test
    void putLanHai_thayToanBoDanhSach() throws Exception {
        String token = dangKyVaDangNhap("me3@example.com");
        putLanguages(token, HAI_NGON_NGU).andExpect(status().isOk());

        putLanguages(token, """
                {"languages":[{"lang":"JA","level":"N4","goal":"COMMUNICATION"}]}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.learningMode").value("single"))
                .andExpect(jsonPath("$.languages.length()").value(1))     // 2 ngôn ngữ cũ đã bị thay hết
                .andExpect(jsonPath("$.languages[0].lang").value("JA"));
    }

    @Test
    void trinhDoKhongThuocNgonNgu_bi400() throws Exception {
        String token = dangKyVaDangNhap("me4@example.com");

        putLanguages(token, """
                {"languages":[{"lang":"EN","level":"N5","goal":"TOEIC"}]}
                """)
                .andExpect(status().isBadRequest())
                // Kiểm đúng LUẬT nào chặn, không chỉ mã 400.
                // ['...'] vì tên khoá có dấu "." và "[" → viết kiểu $.errors.languages[0]... sẽ bị hiểu sai
                .andExpect(jsonPath("$.errors['languages[0].levelMatchesLang']").exists());
    }

    @Test
    void khongCoToken_bi401() throws Exception {
        mockMvc.perform(get("/api/me/profile"))
                .andExpect(status().isUnauthorized());
    }
}