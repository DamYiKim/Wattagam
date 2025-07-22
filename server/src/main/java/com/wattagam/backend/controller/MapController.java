package com.wattagam.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wattagam.backend.dto.DiaryResponse;
import com.wattagam.backend.service.DiaryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/map")
@RequiredArgsConstructor
public class MapController {

    private final DiaryService diaryService;

    @Operation(summary = "지도 기반 감정 일기 조회", description = "지정한 위치(lat, lng)와 선택적 감정(emotion) 기반으로 일기 목록 조회")
    @GetMapping("/diaries")
    public ResponseEntity<List<DiaryResponse>> getDiariesByLocationAndEmotion(
            @Parameter(description = "위도", example = "37.5665") @RequestParam double lat,
            @Parameter(description = "경도", example = "126.9780") @RequestParam double lng,
            @Parameter(description = "감정 필터 (예: HAPPY, SAD 등)", required = false, example = "HAPPY") @RequestParam(required = false) String emotion) {
        return ResponseEntity.ok(diaryService.findByLocationAndEmotion(lat, lng, emotion));
    }
}