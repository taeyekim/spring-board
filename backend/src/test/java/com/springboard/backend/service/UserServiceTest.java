package com.springboard.backend.service;

import com.springboard.backend.dto.request.UpdateProfileRequest;
import com.springboard.backend.dto.response.UserResponse;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private UpdateProfileRequest updateProfileRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("encodedPassword")
                .nickname("테스트유저")
                .role(User.Role.USER)
                .build();

        updateProfileRequest = new UpdateProfileRequest();
        updateProfileRequest.setNickname("새닉네임");
        updateProfileRequest.setPassword("newPassword123");
    }

    @Test
    @DisplayName("프로필 조회 성공")
    void getProfile_Success() {
        // given
        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));

        // when
        UserResponse response = userService.getProfile(1L);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getNickname()).isEqualTo("테스트유저");
    }

    @Test
    @DisplayName("프로필 조회 실패 - 사용자 없음")
    void getProfile_Fail_UserNotFound() {
        // given
        given(userRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.getProfile(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("사용자를 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("프로필 수정 성공 - 닉네임만 변경")
    void updateProfile_Success_NicknameOnly() {
        // given
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setNickname("새닉네임");

        User updatedUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("encodedPassword")
                .nickname("새닉네임")
                .role(User.Role.USER)
                .build();

        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));
        given(userRepository.existsByNickname(anyString())).willReturn(false);
        given(userRepository.save(any(User.class))).willReturn(updatedUser);

        // when
        UserResponse response = userService.updateProfile(1L, request);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getNickname()).isEqualTo("새닉네임");
    }

    @Test
    @DisplayName("프로필 수정 성공 - 비밀번호만 변경")
    void updateProfile_Success_PasswordOnly() {
        // given
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setPassword("newPassword123");

        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));
        given(passwordEncoder.encode(anyString())).willReturn("newEncodedPassword");
        given(userRepository.save(any(User.class))).willReturn(user);

        // when
        UserResponse response = userService.updateProfile(1L, request);

        // then
        assertThat(response).isNotNull();
    }

    @Test
    @DisplayName("프로필 수정 성공 - 닉네임과 비밀번호 모두 변경")
    void updateProfile_Success_Both() {
        // given
        User updatedUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("newEncodedPassword")
                .nickname("새닉네임")
                .role(User.Role.USER)
                .build();

        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));
        given(userRepository.existsByNickname(anyString())).willReturn(false);
        given(passwordEncoder.encode(anyString())).willReturn("newEncodedPassword");
        given(userRepository.save(any(User.class))).willReturn(updatedUser);

        // when
        UserResponse response = userService.updateProfile(1L, updateProfileRequest);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getNickname()).isEqualTo("새닉네임");
    }

    @Test
    @DisplayName("프로필 수정 실패 - 사용자 없음")
    void updateProfile_Fail_UserNotFound() {
        // given
        given(userRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.updateProfile(1L, updateProfileRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("사용자를 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("프로필 수정 실패 - 닉네임 중복")
    void updateProfile_Fail_NicknameDuplicate() {
        // given
        given(userRepository.findById(anyLong())).willReturn(Optional.of(user));
        given(userRepository.existsByNickname("새닉네임")).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userService.updateProfile(1L, updateProfileRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("이미 존재하는 닉네임입니다.");
    }
}