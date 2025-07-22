package com.wattagam.backend.service;

import com.wattagam.backend.common.exception.CustomException; // 이 줄 추가
import com.wattagam.backend.common.exception.ErrorCode;     // 이 줄 추가
import com.wattagam.backend.domain.FrequentPlace;
import com.wattagam.backend.domain.User;
import com.wattagam.backend.dto.FrequentPlaceResponse;
import com.wattagam.backend.repository.FrequentPlaceRepository;
import com.wattagam.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FrequentPlaceService {

    private final FrequentPlaceRepository frequentPlaceRepository;
    private final UserRepository userRepository;

    private User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }


    public List<FrequentPlaceResponse> getTop3FrequentPlaces(UUID userId) {
        List<FrequentPlace> places = frequentPlaceRepository.findByUserUserIdOrderByVisitCountDesc(userId);
        return places.stream()
                .limit(3)
                .map(FrequentPlaceResponse::from)
                .collect(Collectors.toList());
    }


    @Transactional
    public FrequentPlace updateOrCreateFrequentPlace(UUID userId, String placeName, Double latitude, Double longitude) {
        return frequentPlaceRepository.findByUserUserIdAndPlaceName(userId, placeName)
                .map(place -> {
                    place.incrementVisitCount();
                    return frequentPlaceRepository.save(place);
                })
                .orElseGet(() -> {
                    return frequentPlaceRepository.save(FrequentPlace.builder()
                            .user(getUserById(userId))
                            .placeName(placeName)
                            .latitude(latitude)
                            .longitude(longitude)
                            .visitCount(1)
                            .lastVisitedAt(LocalDateTime.now())
                            .build());
                });
    }
}