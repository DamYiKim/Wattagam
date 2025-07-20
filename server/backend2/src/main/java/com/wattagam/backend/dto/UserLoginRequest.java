package com.wattagam.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "사용자 로그인 요청 DTO")
public class UserLoginRequest {

    @NotBlank(message = "아이디는 필수 입력 값입니다.")
    @Schema(description = "사용자 아이디 (이름)")
    private String name;

    @NotBlank(message = "비밀번호는 필수 입력 값입니다.")
    @Schema(description = "비밀번호")
    private String password;
}