package com.wattagam.backend.service;

import com.wattagam.backend.common.exception.CustomException;
import com.wattagam.backend.common.exception.ErrorCode;
import com.wattagam.backend.domain.Profile;
import com.wattagam.backend.domain.User;
import com.wattagam.backend.dto.MypageProfileUpdateRequest;
import com.wattagam.backend.dto.MypageResponse;
import com.wattagam.backend.repository.ProfileRepository;
import com.wattagam.backend.repository.UserRepository; // 이전에 빠져있을 수 있으니 추가 확인
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MypageService {

    private final UserRepository userRepository; // User Repository 필요
    private final ProfileRepository profileRepository;
    private final UserService userService;
    private final AuthService authService; // 로그아웃, 탈퇴에 필요

    public MypageResponse getMyPageInfo() {
        User currentUser = userService.getCurrentAuthenticatedUser();
        Profile profile = currentUser.getProfile();
        if (profile == null) {
            throw new CustomException(ErrorCode.NOT_FOUND);
        }
        return MypageResponse.from(currentUser);
    }

    @Transactional
    public MypageResponse updateProfile(MypageProfileUpdateRequest request) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        Profile profile = Optional.ofNullable(currentUser.getProfile())
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        Optional.ofNullable(request.getNickname()).ifPresent(profile::setNickname);
        Optional.ofNullable(request.getStatusMessage()).ifPresent(profile::setStatusMessage);
        Optional.ofNullable(request.getVarchar()).ifPresent(profile::setVarchar);

        profileRepository.save(profile);

        return MypageResponse.from(currentUser);
    }

    @Transactional
    public void updateProfilePicture(byte[] imageData) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        Profile profile = Optional.ofNullable(currentUser.getProfile())
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        profile.setProfilePicture(imageData);
        profileRepository.save(profile);
    }

    // 통계 및 기타 로그인 주소 생성 부분은 제외됩니다.
    // 기존 logout, withdrawAccount 메서드는 AuthService, UserService가 필요하므로 포함
    public void logout() {
        authService.logout(userService.getCurrentAuthenticatedUser().getUserId());
    }

    @Transactional
    public void withdrawAccount() {
        UUID currentUserId = userService.getCurrentAuthenticatedUser().getUserId();
        authService.logout(currentUserId);
        userService.deactivateUser(currentUserId);
    }

    // 통계 관련 메서드는 이곳에서 제외됩니다.
    // List<DiaryResponse> getMonthlyCalendarSummary(int year, int month) {...}
    // List<EmotionStatisticResponse> getMonthlyEmotionGraph(int year, int month) {...}
    // List<FrequentPlaceResponse> getTopFrequentPlaces() {...}
    // DiaryResponse getDetailedDiaryEmotion(UUID diaryId) {...}
    // String getDiaryShareUrl(UUID diaryId) {...}
}