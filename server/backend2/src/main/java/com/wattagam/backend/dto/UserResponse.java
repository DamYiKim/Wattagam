package com.wattagam.backend.dto;

import com.wattagam.backend.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "사용자 정보 응답 DTO")
public class UserResponse {
    @Schema(description = "사용자 ID")
    private UUID userId;

    @Schema(description = "사용자 이름 (아이디)")
    private String name;

    @Schema(description = "이메일 주소")
    private String email;

    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getEmail());
    }
}