package com.nomnom.linguacore.controller;

import com.nomnom.linguacore.dto.response.StatsOverviewResponse;
import com.nomnom.linguacore.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public ResponseEntity<StatsOverviewResponse> getOverview() {
        return ResponseEntity.ok(statsService.getOverview());
    }
}