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

    @Schema(description = "사용자 ID (서비스에서 현재 인증된 사용자로 설정됩니다.)")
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
    private Double latitude;

    @Schema(description = "경도")
    private Double longitude;

    @Schema(description = "즐겨찾기 여부")
    private Boolean bookmark;

    @Schema(description = "Google 장소명 또는 Place ID")
    private String googlePlace;

    public Diary toEntity() {
        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setTitle(title);
        diary.setContent(content);
        diary.setEmotion(emotion);
        diary.setDate(date);
        diary.setLatitude(latitude != null ? latitude : 0.0);
        diary.setLongitude(longitude != null ? longitude : 0.0);
        diary.setBookmark(bookmark != null ? bookmark : false);
        diary.setGooglePlace(googlePlace);
        return diary;
    }
}