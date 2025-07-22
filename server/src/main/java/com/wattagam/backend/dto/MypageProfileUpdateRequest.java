package com.wattagam.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "마이페이지 프로필 업데이트 요청 DTO")
public class MypageProfileUpdateRequest {

    @Schema(description = "업데이트할 닉네임")
    private String nickname;

    @Schema(description = "업데이트할 상태 메시지")
    private String statusMessage;

    @Schema(description = "업데이트할 varchar 필드 (용도에 따라 변경)")
    private String varchar;
}