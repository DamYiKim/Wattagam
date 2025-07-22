package com.wattagam.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LocationResponse {

    @Schema(description = "장소 이름")
    private String name;

    @Schema(description = "위도")
    private double lat;

    @Schema(description = "경도")
    private double lng;
}