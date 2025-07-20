package com.wattagam.backend.controller;

import com.wattagam.backend.common.response.ApiResponse;
import com.wattagam.backend.dto.TokenResponse;
import com.wattagam.backend.dto.UserLoginRequest;
import com.wattagam.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "인증", description = "사용자 인증 및 토큰 관리 API")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "로그인", description = "사용자 인증 및 액세스/리프레시 토큰 발급")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody UserLoginRequest request) {
        TokenResponse response = authService.authenticateAndGenerateTokens(request);
        return ResponseEntity.ok(ApiResponse.success(response, "로그인 성공"));
    }

    @Operation(summary = "액세스 토큰 재발급", description = "유효한 리프레시 토큰으로 새로운 액세스 토큰 및 리프레시 토큰 발급")
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<TokenResponse>> refreshAccessToken(@RequestBody String refreshToken) {
        TokenResponse response = authService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(ApiResponse.success(response, "액세스 토큰 재발급 성공"));
    }

    @Operation(summary = "로그아웃", description = "현재 사용자의 리프레시 토큰 무효화")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        authService.logout(authService.getCurrentAuthenticatedUser().getUserId());
        return ResponseEntity.ok(ApiResponse.success("로그아웃 되었습니다."));
    }
}