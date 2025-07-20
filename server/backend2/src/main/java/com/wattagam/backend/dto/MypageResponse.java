package com.wattagam.backend.dto;

import com.wattagam.backend.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@Builder
@Schema(description = "마이페이지 정보 응답 DTO")
public class MypageResponse {
    @Schema(description = "사용자 ID")
    private UUID userId;

    @Schema(description = "사용자 이름 (아이디)")
    private String name;

    @Schema(description = "이메일 주소")
    private String email;

    @Schema(description = "닉네임")
    private String nickname;

    @Schema(description = "상태 메시지")
    private String statusMessage;

    @Schema(description = "varchar 필드")
    private String varchar;

    @Schema(description = "프로필 사진 존재 여부 (직접 이미지 데이터는 포함하지 않음)")
    private boolean hasProfilePicture;

    public static MypageResponse from(User user) {
        boolean hasPic = user.getProfile() != null && user.getProfile().getProfilePicture() != null && user.getProfile().getProfilePicture().length > 0;
        return MypageResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .nickname(user.getProfile() != null ? user.getProfile().getNickname() : null)
                .statusMessage(user.getProfile() != null ? user.getProfile().getStatusMessage() : null)
                .varchar(user.getProfile() != null ? user.getProfile().getVarchar() : null)
                .hasProfilePicture(hasPic)
                .build();
    }
}