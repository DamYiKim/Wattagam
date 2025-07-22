package com.wattagam.backend.controller;

import com.wattagam.backend.common.response.ApiResponse;
import com.wattagam.backend.dto.UserRegisterRequest;
import com.wattagam.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "사용자", description = "사용자 계정 관리 API")
public class UserController {

    private final UserService userService;

    @Operation(summary = "회원가입", description = "새로운 사용자 계정을 생성")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody UserRegisterRequest request) {
        userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED.value(), "회원가입이 성공적으로 완료되었습니다."));
    }


    @Operation(summary = "아이디 찾기", description = "이메일을 통해 사용자 아이디를 찾습니다.")
    @PostMapping("/find-id")
    public ResponseEntity<ApiResponse<String>> findId(@Parameter(description = "사용자 이메일") @RequestBody String email) {
        String name = userService.findNameByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(name, "사용자 ID를 찾았습니다."));
    }

    @Operation(summary = "비밀번호 재설정", description = "본인 인증 후 새로운 비밀번호로 재설정합니다.")
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Parameter(description = "사용자 아이디") @RequestParam String name,
            @Parameter(description = "새로운 비밀번호") @RequestParam @Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하로 입력해주세요.") String newPassword) {
        userService.resetPassword(name, newPassword);
        return ResponseEntity.ok(ApiResponse.success("비밀번호가 성공적으로 재설정되었습니다."));
    }

}