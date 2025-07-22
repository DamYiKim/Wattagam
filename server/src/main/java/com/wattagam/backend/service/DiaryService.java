package com.wattagam.backend.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import com.wattagam.backend.common.exception.CustomException;
import com.wattagam.backend.common.exception.ErrorCode;
import com.wattagam.backend.domain.Diary;
import com.wattagam.backend.domain.User;
import com.wattagam.backend.dto.DiaryRequest;
import com.wattagam.backend.dto.DiaryResponse;
import com.wattagam.backend.dto.DiaryShareRequest;
import com.wattagam.backend.dto.EmotionStatisticResponse;
import com.wattagam.backend.dto.FrequentPlaceResponse;
import com.wattagam.backend.dto.MonthlyDiarySummaryResponse;
import com.wattagam.backend.repository.DiaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wattagam.backend.domain.Emotion;
import com.wattagam.backend.repository.EmotionRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiaryService {

    private final DiaryRepository diaryRepository;
    private final UserService userService;
    private final LocationSearchService locationSearchService;
    private final FrequentPlaceService frequentPlaceService;
    private final EmotionRepository emotionRepository;

    private User getCurrentUser() {
        return userService.getCurrentAuthenticatedUser();
    }

    @Transactional
    public DiaryResponse createDiary(DiaryRequest request) {
        User currentUser = getCurrentUser();
        request.setUserId(currentUser.getUserId());

        Diary diary = request.toEntity();
        diary.setUserId(currentUser.getUserId());

        Diary saved = diaryRepository.save(diary);

        if (request.getGooglePlace() != null && request.getLatitude() != null && request.getLongitude() != null) {
            frequentPlaceService.updateOrCreateFrequentPlace(
                    currentUser.getUserId(),
                    request.getGooglePlace(),
                    request.getLatitude(),
                    request.getLongitude()
            );
        }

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

    public List<DiaryResponse> findByLocationAndEmotion(double lat, double lng, String emotion) {
        return diaryRepository.findWithinRadius(lat, lng, 1.0).stream()
                .filter(diary -> emotion == null || (diary.getEmotion() != null && diary.getEmotion().equalsIgnoreCase(emotion)))
                .map(DiaryResponse::from)
                .collect(Collectors.toList());
    }

    public List<DiaryResponse> filterDiaries(UUID userId, String emotionType, LocalDate date) {
        List<Diary> diaries = diaryRepository.findByUserEmotionDate(userId, emotionType, date);
        return diaries.stream().map(DiaryResponse::from).collect(Collectors.toList());
    }

    public List<EmotionStatisticResponse> getEmotionStats(UUID userId, YearMonth ym) {
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        return diaryRepository.getEmotionStatistics(userId, startDate, endDate);
    }

    public List<FrequentPlaceResponse> getFrequentPlaces(UUID userId, YearMonth ym) {
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        return diaryRepository.getFrequentPlaces(userId, startDate, endDate);
    }

    @Transactional
    public DiaryResponse toggleBookmark(UUID diaryId) {
        User currentUser = getCurrentUser();
        Diary diary = diaryRepository.findById(diaryId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        if (!diary.getUserId().equals(currentUser.getUserId())) {
            throw new CustomException(ErrorCode.HANDLE_ACCESS_DENIED);
        }

        diary.setBookmark(!diary.getBookmark());
        Diary updated = diaryRepository.save(diary);
        return DiaryResponse.from(updated);
    }

    @Transactional
    public DiaryResponse updateDiaryShareStatus(UUID diaryId, DiaryShareRequest request) {
        User currentUser = getCurrentUser();
        Diary diary = diaryRepository.findById(diaryId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        if (!diary.getUserId().equals(currentUser.getUserId())) {
            throw new CustomException(ErrorCode.HANDLE_ACCESS_DENIED);
        }

        diary.setIsShared(request.getIsShared());
        if (request.getIsShared()) {
            diary.setShareUrl("https://your.app.com/share/diary/" + diary.getDiaryId().toString());
        } else {
            diary.setShareUrl(null);
        }

        return DiaryResponse.from(diaryRepository.save(diary));
    }

    public DiaryResponse getPublicOrOwnedDiaryById(UUID diaryId) {
        Diary diary = diaryRepository.findById(diaryId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        User currentUser = null;
        try {
            currentUser = userService.getCurrentAuthenticatedUser();
        } catch (CustomException e) {
            if (e.getErrorCode() != ErrorCode.UNAUTHORIZED) {
                throw e;
            }
        }

        if (diary.getIsShared() != null && diary.getIsShared()) {
            return DiaryResponse.from(diary);
        } else if (currentUser != null && diary.getUserId().equals(currentUser.getUserId())) {
            return DiaryResponse.from(diary);
        } else {
            throw new CustomException(ErrorCode.HANDLE_ACCESS_DENIED);
        }
    }

    public MonthlyDiarySummaryResponse getMonthlyDiarySummary(int year, int month) {
        UUID currentUserId = getCurrentUser().getUserId();
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = YearMonth.of(year, month).atEndOfMonth();

        List<Diary> diariesInMonth = diaryRepository.findByUserIdAndDateBetweenOrderByDateAsc(currentUserId, startDate, endDate);

        Map<LocalDate, List<MonthlyDiarySummaryResponse.DailySummary>> dailySummaries = diariesInMonth.stream()
                .collect(Collectors.groupingBy(Diary::getDate,
                        Collectors.mapping(diary ->
                                        new MonthlyDiarySummaryResponse.DailySummary(
                                                diary.getDiaryId(),
                                                diary.getTitle(),
                                                List.of(diary.getEmotion())
                                        ),
                                Collectors.toList()
                        )
                ));

        return new MonthlyDiarySummaryResponse(year, month, dailySummaries);
    }
}