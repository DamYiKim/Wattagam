package com.wattagam.backend.controller;

import com.wattagam.backend.common.exception.CustomException;
import com.wattagam.backend.common.exception.ErrorCode;
import com.wattagam.backend.common.response.ApiResponse;
import com.wattagam.backend.dto.MypageProfileUpdateRequest;
import com.wattagam.backend.dto.MypageResponse;
import com.wattagam.backend.service.MypageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/mypage")
@RequiredArgsConstructor
@Tag(name = "마이페이지", description = "사용자 프로필 및 설정 관리 API")
public class MypageController {

    private final MypageService mypageService;

    @Operation(summary = "마이페이지 정보 조회", description = "현재 로그인된 사용자의 마이페이지 정보 (프로필 포함) 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<MypageResponse>> getMypageInfo() {
        MypageResponse response = mypageService.getMyPageInfo();
        return ResponseEntity.ok(ApiResponse.success(response, "마이페이지 정보 조회 성공"));
    }

    @Operation(summary = "프로필 설정 업데이트", description = "현재 로그인된 사용자의 프로필 (닉네임, 상태 메시지 등) 업데이트")
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<MypageResponse>> updateProfile(@Valid @RequestBody MypageProfileUpdateRequest request) {
        MypageResponse response = mypageService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.success(response, "프로필 정보가 성공적으로 업데이트되었습니다."));
    }

    @Operation(summary = "프로필 사진 업데이트", description = "현재 로그인된 사용자의 프로필 사진을 업데이트합니다. 이미지 파일 (JPEG, PNG 등)을 직접 업로드하세요.")
    @PostMapping(value = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Void>> updateProfilePicture(
            @Parameter(description = "업로드할 프로필 이미지 파일", required = true) @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new CustomException(ErrorCode.INVALID_INPUT_VALUE);
            }
            mypageService.updateProfilePicture(file.getBytes());
            return ResponseEntity.ok(ApiResponse.success("프로필 사진이 성공적으로 업데이트되었습니다."));
        } catch (IOException e) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "계정 탈퇴", description = "현재 로그인된 사용자의 계정을 탈퇴 (삭제)")
    @DeleteMapping("/withdraw")
    public ResponseEntity<ApiResponse<Void>> withdraw() {
        mypageService.withdrawAccount();
        return ResponseEntity.ok(ApiResponse.success("계정이 성공적으로 탈퇴되었습니다."));
    }

}