package com.wattagam.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyDiarySummaryResponse {
    private int year;
    private int month;
    private Map<LocalDate, List<DailySummary>> dailySummaries;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailySummary {
        private UUID diaryId;
        private String title;
        private List<String> emotionTypes;
    }
}