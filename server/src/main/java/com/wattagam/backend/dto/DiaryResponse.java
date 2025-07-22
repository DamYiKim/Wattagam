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

    private UUID diaryId;

    private UUID userId;

    private String title;

    private String content;

    private String emotion;

    private LocalDate date;

    private double latitude;

    private double longitude;

    private boolean bookmark;

    private String googlePlace;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean isShared;

    private String shareUrl;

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
                .bookmark(diary.getBookmark() != null ? diary.getBookmark() : false)
                .googlePlace(diary.getGooglePlace())
                .createdAt(diary.getCreatedAt())
                .updatedAt(diary.getUpdatedAt())
                .isShared(diary.getIsShared() != null ? diary.getIsShared() : false)
                .shareUrl(diary.getShareUrl())
                .build();
    }
}