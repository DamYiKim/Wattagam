package com.wattagam.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmotionStatisticResponse {

    @Schema(description = "감정 유형")
    private String emotion;

    @Schema(description = "감정별 일기 개수")
    private int count;
}