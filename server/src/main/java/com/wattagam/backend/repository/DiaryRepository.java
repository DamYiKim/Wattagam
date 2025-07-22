package com.wattagam.backend.repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wattagam.backend.domain.Diary;
import com.wattagam.backend.dto.EmotionStatisticResponse;
import com.wattagam.backend.dto.FrequentPlaceResponse;

@Repository
public interface DiaryRepository extends JpaRepository<Diary, UUID> {

    List<Diary> findByUserIdAndDateBetweenOrderByDateAsc(UUID userId, LocalDate startDate, LocalDate endDate);

    List<Diary> findByUserIdOrderByDateDesc(UUID userId);

    @Query("""
        SELECT d FROM Diary d
        WHERE SQRT(POWER(d.latitude - :lat, 2) + POWER(d.longitude - :lng, 2)) * 111 <= :radiusKm
    """)
    List<Diary> findWithinRadius(@Param("lat") double lat,
                                 @Param("lng") double lng,
                                 @Param("radiusKm") double radiusKm);

    @Query("""
        SELECT d FROM Diary d
        WHERE d.userId = :userId AND d.emotion = :emotionType AND d.date = :date
    """)
    List<Diary> findByUserEmotionDate(@Param("userId") UUID userId,
                                      @Param("emotionType") String emotionType,
                                      @Param("date") LocalDate date);

    @Query("""
        SELECT new com.wattagam.backend.dto.EmotionStatisticResponse(d.emotion, COUNT(d.emotion))
        FROM Diary d
        WHERE d.userId = :userId AND d.date >= :startDate AND d.date <= :endDate
        GROUP BY d.emotion
        ORDER BY COUNT(d.emotion) DESC
    """)
    List<EmotionStatisticResponse> getEmotionStatistics(
            @Param("userId") UUID userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT new com.wattagam.backend.dto.FrequentPlaceResponse(d.googlePlace, d.latitude, d.longitude, COUNT(d.googlePlace))
        FROM Diary d
        WHERE d.userId = :userId AND d.googlePlace IS NOT NULL AND d.date >= :startDate AND d.date <= :endDate
        GROUP BY d.googlePlace, d.latitude, d.longitude
        ORDER BY COUNT(d.googlePlace) DESC
    """)
    List<FrequentPlaceResponse> getFrequentPlaces(
            @Param("userId") UUID userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}