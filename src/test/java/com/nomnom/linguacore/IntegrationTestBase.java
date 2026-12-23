package com.nomnom.linguacore;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Lớp cha cho mọi test tích hợp. 3 annotation dưới đây được lớp con TỰ THỪA HƯỞNG,
// nên lớp con chỉ cần "extends IntegrationTestBase" là đủ.
@SpringBootTest          // khởi động toàn bộ ứng dụng Spring
@AutoConfigureMockMvc    // tạo MockMvc để gửi request giả mà không cần chạy server thật
@Transactional           // mỗi test chạy trong một giao dịch, xong thì rollback → DB không giữ dữ liệu test
abstract class IntegrationTestBase {   // abstract: JUnit không chạy chính lớp này như một lớp test

    @Autowired
    protected MockMvc mockMvc;           // protected: lớp con dùng được
    @Autowired
    protected ObjectMapper objectMapper;

    // Đăng ký một tài khoản mới rồi đăng nhập, trả về token.
    protected String dangKyVaDangNhap(String email) throws Exception {
        String taiKhoan = objectMapper.writeValueAsString(Map.of(
                "email", email,
                "password", "matkhau123",
                "displayName", "Test User"
        ));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(taiKhoan))
                .andExpect(status().isCreated());

        String ketQua = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(taiKhoan))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(ketQua).get("token").asText();
    }
}