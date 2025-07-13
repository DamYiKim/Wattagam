package com.wattagam.backend.repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wattagam.backend.domain.Diary;
import com.wattagam.backend.dto.EmotionStatisticResponse;
import com.wattagam.backend.dto.FrequentPlaceResponse;

public interface DiaryRepository extends JpaRepository<Diary, UUID> {

    @Query("""
        SELECT d FROM Diary d
        WHERE SQRT(POWER(d.latitude - :lat, 2) + POWER(d.longitude - :lng, 2)) * 111 <= :radiusKm
    """)
    List<Diary> findWithinRadius(@Param("lat") double lat,
                                 @Param("lng") double lng,
                                 @Param("radiusKm") double radiusKm);

    @Query("""
        SELECT d FROM Diary d
        WHERE d.userId = :userId AND d.emotion = (
            SELECT e.emotionType FROM Emotion e WHERE e.emotionId = :emotionId
        ) AND d.date = :date
    """)
    List<Diary> findByUserEmotionDate(@Param("userId") UUID userId,
                                      @Param("emotionId") UUID emotionId,
                                      @Param("date") LocalDate date);

    @Query(value = "-- 통계용 감정 집계 쿼리 작성 필요 --", nativeQuery = true)
    List<EmotionStatisticResponse> getEmotionStatistics(@Param("userId") UUID userId,
                                                        @Param("yearMonth") YearMonth ym);

    @Query(value = "-- 자주 가는 장소 집계 쿼리 작성 필요 --", nativeQuery = true)
    List<FrequentPlaceResponse> getFrequentPlaces(@Param("userId") UUID userId,
                                                  @Param("yearMonth") YearMonth ym);
}