package com.wattagam.backend.dto;

import com.wattagam.backend.domain.FrequentPlace;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FrequentPlaceResponse {

    private String placeName;

    private double latitude;

    private double longitude;

    private int visitCount;

    public static FrequentPlaceResponse from(FrequentPlace place) {
        return FrequentPlaceResponse.builder()
                .placeName(place.getPlaceName())
                .latitude(place.getLatitude() != null ? place.getLatitude() : 0.0)
                .longitude(place.getLongitude() != null ? place.getLongitude() : 0.0)
                .visitCount(place.getVisitCount() != null ? place.getVisitCount() : 0)
                .build();
    }
}