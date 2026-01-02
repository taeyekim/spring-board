package com.springboard.backend.service;

import com.springboard.backend.dto.request.LoginRequest;
import com.springboard.backend.dto.request.SignupRequest;
import com.springboard.backend.dto.response.AuthResponse;
import com.springboard.backend.dto.response.LoginResponse;
import com.springboard.backend.entity.User;
import com.springboard.backend.repository.UserRepository;
import com.springboard.backend.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    // 회원가입
    @Transactional
    public AuthResponse signup(SignupRequest request) {
        // 1. 이메일 중복 체크
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("이미 존재하는 이메일입니다.");
        }

        // 닉네임 중복 체크
        if (userRepository.existsByNickname(request.getNickname())) {
            throw new RuntimeException("이미 존재하는 닉네임입니다.");
        }

        // 3. 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 4. User Entity 생성
        User user = User.builder()
                .email(request.getEmail())
                .password(encodedPassword)
                .nickname(request.getNickname())
                .role(User.Role.USER)
                .build();

        // 5. DB에 저장
        User savedUser = userRepository.save(user);

        // 6. DTO로 변환하여 반환
        return AuthResponse.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .nickname(savedUser.getNickname())
                .createdAt(savedUser.getCreatedAt())
                .build();
    }

    // 로그인 (JWT 토큰 생성)
    @Transactional
    public LoginResponse login(LoginRequest request) {

        // 1. 이메일로 사용자 찾기
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("이메일 또는 비밀번호가 올바르지 않습니다."));

        // 2. 비밀번호 확인
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        // 3. JWT 토큰 생성 (나중에 구현)
        String accessToken = jwtTokenProvider.generateToken(user.getId(), user.getEmail());

        // 4. LoginResponse 반환
        return LoginResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(86400000L) // 24시간 (밀리초)
                .build();
    }
}
