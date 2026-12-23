package com.nomnom.linguacore.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatsServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);   // hôm qua là 28/2 → kiểm luôn việc sang tháng

    @Test
    void chuaOnLanNao_bang0() {
        assertEquals(0, StatsService.streak(Set.of(), TODAY));
    }

    @Test
    void onLienTiepDenHomNay() {
        assertEquals(3, StatsService.streak(Set.of(TODAY, TODAY.minusDays(1), TODAY.minusDays(2)), TODAY));
    }

    @Test
    void homNayChuaOn_giuStreakDenHomQua() {
        assertEquals(2, StatsService.streak(Set.of(TODAY.minusDays(1), TODAY.minusDays(2)), TODAY));
    }

    @Test
    void boCaHomQua_ve0() {
        assertEquals(0, StatsService.streak(Set.of(TODAY.minusDays(2), TODAY.minusDays(3)), TODAY));
    }

    @Test
    void ngatQuang_chiDemDoanGanNhat() {
        assertEquals(1, StatsService.streak(Set.of(TODAY, TODAY.minusDays(2), TODAY.minusDays(3)), TODAY));
    }
}