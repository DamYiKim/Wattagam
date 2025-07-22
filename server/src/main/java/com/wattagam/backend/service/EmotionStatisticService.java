package com.wattagam.backend.service;

import com.wattagam.backend.common.exception.CustomException;
import com.wattagam.backend.common.exception.ErrorCode;
import com.wattagam.backend.domain.EmotionStatistic;
import com.wattagam.backend.domain.User;
import com.wattagam.backend.repository.EmotionStatisticRepository;
import com.wattagam.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmotionStatisticService {

    private final EmotionStatisticRepository emotionStatisticRepository;
    private final UserRepository userRepository;

    private User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }

    @Transactional
    public void updateOrCreateMonthlyEmotionStatistics(UUID userId, int year, int month, UUID emotionId, int count, String comment) {
        LocalDate statisticDate = LocalDate.of(year, month, 1);

        List<EmotionStatistic> existingStats = emotionStatisticRepository.findByUserUserIdAndDateAndEmotionId(userId, statisticDate, emotionId);

        if (!existingStats.isEmpty()) {
            EmotionStatistic stat = existingStats.get(0);
            stat.setCount(count);
            stat.setComment(comment);
            emotionStatisticRepository.save(stat);
        } else {
            EmotionStatistic stat = EmotionStatistic.builder()
                    .user(getUserById(userId))
                    .emotionId(emotionId)
                    .date(statisticDate)
                    .count(count)
                    .monthly(true)
                    .comment(comment)
                    .build();
            emotionStatisticRepository.save(stat);
        }
    }
}