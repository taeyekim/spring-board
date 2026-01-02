package com.springboard.backend.service;

import com.springboard.backend.dto.request.UpdateProfileRequest;
import com.springboard.backend.dto.response.UserResponse;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 프로필 조회
    public UserResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        return UserResponse.from(user);
    }

    // 프로필 수정
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // 닉네임 수정
        if (request.getNickname() != null && !request.getNickname().isBlank()) {
            //닉네임 중복 체크
            if (userRepository.existsByNickname(request.getNickname()) &&
            !user.getNickname().equals(request.getNickname())) {
                throw new RuntimeException("이미 존재하는 닉네임입니다.");
            }
            user.updateNickname(request.getNickname());
        }

        // 비밀번호 수정
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            user.updatePassword(encodedPassword);
        }

        // 변경사항 저장 (JPA가 자동으로 감지하여 UPDATE 실행)
        User updatedUser = userRepository.save(user);

        return UserResponse.from(updatedUser);
    }
}
