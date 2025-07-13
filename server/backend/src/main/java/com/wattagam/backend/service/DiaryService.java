package com.wattagam.backend.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.wattagam.backend.domain.Diary;
import com.wattagam.backend.dto.DiaryRequest;
import com.wattagam.backend.dto.DiaryResponse;
import com.wattagam.backend.dto.EmotionStatisticResponse;
import com.wattagam.backend.dto.FrequentPlaceResponse;
import com.wattagam.backend.repository.DiaryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiaryService {

    private final DiaryRepository diaryRepository;

    public DiaryResponse createDiary(DiaryRequest request) {
        Diary diary = request.toEntity();
        Diary saved = diaryRepository.save(diary);
        return DiaryResponse.from(saved);
    }

    public List<DiaryResponse> getAllDiaries() {
        return diaryRepository.findAll().stream()
                .map(DiaryResponse::from)
                .collect(Collectors.toList());
    }

    public List<DiaryResponse> findByLocation(double lat, double lng, double radiusKm) {
        return diaryRepository.findWithinRadius(lat, lng, radiusKm).stream()
                .map(DiaryResponse::from)
                .collect(Collectors.toList());
    }

    public List<DiaryResponse> filterDiaries(UUID userId, UUID emotionId, LocalDate date) {
        return diaryRepository.findByUserEmotionDate(userId, emotionId, date).stream()
                .map(DiaryResponse::from)
                .collect(Collectors.toList());
    }

    public List<EmotionStatisticResponse> getEmotionStats(UUID userId, YearMonth ym) {
        return diaryRepository.getEmotionStatistics(userId, ym);
    }

    public List<FrequentPlaceResponse> getFrequentPlaces(UUID userId, YearMonth ym) {
        return diaryRepository.getFrequentPlaces(userId, ym);
    }

    public DiaryResponse toggleBookmark(UUID diaryId) {
        Diary diary = diaryRepository.findById(diaryId)
                .orElseThrow(() -> new IllegalArgumentException("Diary not found: " + diaryId));
        diary.setBookmark(!diary.isBookmark());
        Diary updated = diaryRepository.save(diary);
        return DiaryResponse.from(updated);
    }

    public List<DiaryResponse> findByLocationAndEmotion(double lat, double lng, String emotion) {
        return diaryRepository.findWithinRadius(lat, lng, 1.0).stream()
                .filter(diary -> emotion == null || diary.getEmotion().equals(emotion))
                .map(DiaryResponse::from)
                .collect(Collectors.toList());
    }
}