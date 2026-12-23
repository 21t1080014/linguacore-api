package com.nomnom.linguacore.controller;

import com.nomnom.linguacore.dto.request.UpdateLanguagesRequest;
import com.nomnom.linguacore.dto.response.ProfileResponse;
import com.nomnom.linguacore.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")   // "me" = người đang đăng nhập; không nhận userId trên URL nên không thể đọc hồ sơ người khác
public class MeController {
    private final ProfileService profileService;

    public MeController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getProfile() {
        return ResponseEntity.ok(profileService.getProfile());
    }

    @PutMapping("/languages")
    public ResponseEntity<ProfileResponse> updateLanguages(@Valid @RequestBody UpdateLanguagesRequest request) {
        return ResponseEntity.ok(profileService.updateLanguages(request));
    }
}