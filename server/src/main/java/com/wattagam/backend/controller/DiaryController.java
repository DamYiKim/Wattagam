package com.wattagam.backend.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wattagam.backend.dto.DiaryRequest;
import com.wattagam.backend.dto.DiaryResponse;
import com.wattagam.backend.dto.DiaryShareRequest; // DiaryShareRequest 임포트 추가
import com.wattagam.backend.dto.EmotionStatisticResponse;
import com.wattagam.backend.dto.FrequentPlaceResponse;
import com.wattagam.backend.service.DiaryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag; // Tag 임포트 추가
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/diaries")
@RequiredArgsConstructor
@Tag(name = "일기", description = "감정 일기 생성, 조회 및 관리 API")
public class DiaryController {

    private final DiaryService diaryService;

    @Operation(summary = "일기 생성", description = "새로운 감정 일기를 생성")
    @PostMapping
    public ResponseEntity<DiaryResponse> createDiary(@RequestBody DiaryRequest request) {
        return ResponseEntity.ok(diaryService.createDiary(request));
    }

    @Operation(summary = "반경 내 일기 조회", description = "위도/경도 기준으로 반경 내의 일기 반환")
    @GetMapping
    public ResponseEntity<List<DiaryResponse>> findNearby(
            @Parameter(description = "위도") @RequestParam double lat,
            @Parameter(description = "경도") @RequestParam double lng,
            @Parameter(description = "검색 반경 (km)", example = "1.0") @RequestParam(defaultValue = "1.0") double radiusKm) {
        return ResponseEntity.ok(diaryService.findByLocation(lat, lng, radiusKm));
    }

    @Operation(summary = "일기 필터링", description = "사용자, 감정 타입, 날짜 기준으로 일기 필터링")
    @GetMapping("/filter")
    public ResponseEntity<List<DiaryResponse>> filterDiaries(
            @Parameter(description = "사용자 ID") @RequestParam UUID userId,
            @Parameter(description = "감정 타입 (예: HAPPY, SAD 등)") @RequestParam String emotionType,
            @Parameter(description = "일기 날짜", example = "2025-06-01") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(diaryService.filterDiaries(userId, emotionType, date));
    }

    @Operation(summary = "감정 통계 조회", description = "지정한 연월에 대해 감정 통계를 반환합니다.")
    @GetMapping("/statistics")
    public ResponseEntity<List<EmotionStatisticResponse>> getEmotionStats(
            @Parameter(description = "사용자 ID") @RequestParam UUID userId,
            @Parameter(description = "년-월 형식 (예: 2025-06)", example = "2025-06") @RequestParam String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth);
        return ResponseEntity.ok(diaryService.getEmotionStats(userId, ym));
    }

    @Operation(summary = "자주 가는 장소 조회", description = "지정한 연월에 대해 자주 등장한 장소 목록 반환")
    @GetMapping("/frequent")
    public ResponseEntity<List<FrequentPlaceResponse>> getFrequentPlaces(
            @Parameter(description = "사용자 ID") @RequestParam UUID userId,
            @Parameter(description = "년-월 형식 (예: 2025-06)", example = "2025-06") @RequestParam String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth);
        return ResponseEntity.ok(diaryService.getFrequentPlaces(userId, ym));
    }

    @Operation(summary = "북마크 토글", description = "일기의 북마크 상태 토글")
    @PatchMapping("/{diaryId}/bookmark")
    public ResponseEntity<DiaryResponse> toggleBookmark(
            @Parameter(description = "일기 ID") @PathVariable UUID diaryId) {
        return ResponseEntity.ok(diaryService.toggleBookmark(diaryId));
    }

    @Operation(summary = "지도 기반 감정 일기 조회", description = "지정한 위치(lat, lng)와 선택적 감정(emotion) 기반으로 일기 목록 조회")
    @GetMapping("/by-location-emotion") // 기존 GET / 에서 경로를 분리 (겹치지 않도록)
    public ResponseEntity<List<DiaryResponse>> getDiariesByLocationAndEmotion(
            @Parameter(description = "위도", example = "37.5665") @RequestParam double lat,
            @Parameter(description = "경도", example = "126.9780") @RequestParam double lng,
            @Parameter(description = "감정 필터 (예: HAPPY, SAD 등)", required = false, example = "HAPPY") @RequestParam(required = false) String emotion) {
        return ResponseEntity.ok(diaryService.findByLocationAndEmotion(lat, lng, emotion));
    }

    @Operation(summary = "일기 공유 상태 토글", description = "특정 일기의 공유 상태를 변경 (공유/공유 해제)하고 공유 URL을 반환")
    @PostMapping("/{diaryId}/share")
    public ResponseEntity<DiaryResponse> updateDiaryShareStatus(
            @Parameter(description = "일기 ID") @PathVariable UUID diaryId,
            @RequestBody DiaryShareRequest request) {
        return ResponseEntity.ok(diaryService.updateDiaryShareStatus(diaryId, request));
    }

    @Operation(summary = "일기 상세 조회", description = "특정 일기의 상세 정보를 조회 (공유되거나 본인 일기)")
    @GetMapping("/detail/{diaryId}")
    public ResponseEntity<DiaryResponse> getDiaryDetail(@PathVariable UUID diaryId) {
        return ResponseEntity.ok(diaryService.getPublicOrOwnedDiaryById(diaryId));
    }
}