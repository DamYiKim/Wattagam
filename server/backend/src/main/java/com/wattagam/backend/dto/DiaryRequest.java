package com.wattagam.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.wattagam.backend.domain.Diary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "일기 생성 요청 DTO")
public class DiaryRequest {

    @Schema(description = "사용자 ID")
    private UUID userId;

    @Schema(description = "일기 제목")
    private String title;

    @Schema(description = "일기 내용")
    private String content;

    @Schema(description = "감정")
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

    public Diary toEntity() {
        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setTitle(title);
        diary.setContent(content);
        diary.setEmotion(emotion);
        diary.setDate(date);
        diary.setLatitude(latitude);
        diary.setLongitude(longitude);
        diary.setBookmark(bookmark);
        diary.setGooglePlace(googlePlace);
        diary.setCreatedAt(LocalDateTime.now());
        diary.setUpdatedAt(LocalDateTime.now());
        return diary;
    }
}