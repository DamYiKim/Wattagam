package com.wattagam.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "일기 공유 상태 변경 요청 DTO")
public class DiaryShareRequest {
    @NotNull(message = "공유 상태는 필수입니다.")
    @Schema(description = "일기 공유 여부 (true: 공유, false: 공유 해제)")
    private Boolean isShared;
}