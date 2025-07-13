package com.wattagam.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.wattagam.backend.domain.Diary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiaryResponse {

    @Schema(description = "일기 ID")
    private UUID diaryId;

    @Schema(description = "작성자 사용자 ID")
    private UUID userId;

    @Schema(description = "일기 제목")
    private String title;

    @Schema(description = "일기 내용")
    private String content;

    @Schema(description = "감정 타입")
    private String emotion;

    @Schema(description = "작성 날짜")
    private LocalDate date;

    @Schema(description = "위도")
    private double latitude;

    @Schema(description = "경도")
    private double longitude;

    @Schema(description = "즐겨찾기 여부")
    private boolean bookmark;

    @Schema(description = "Google 장소명")
    private String googlePlace;

    @Schema(description = "생성 시각")
    private LocalDateTime createdAt;

    @Schema(description = "수정 시각")
    private LocalDateTime updatedAt;

    public static DiaryResponse from(Diary diary) {
        return DiaryResponse.builder()
                .diaryId(diary.getDiaryId())
                .userId(diary.getUserId())
                .title(diary.getTitle())
                .content(diary.getContent())
                .emotion(diary.getEmotion())
                .date(diary.getDate())
                .latitude(diary.getLatitude())
                .longitude(diary.getLongitude())
                .bookmark(diary.isBookmark())
                .googlePlace(diary.getGooglePlace())
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .build();
    }
}