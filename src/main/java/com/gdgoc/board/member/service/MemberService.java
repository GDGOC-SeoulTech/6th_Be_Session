package com.gdgoc.board.member.service;

import com.gdgoc.board.global.exception.CustomException;
import com.gdgoc.board.global.exception.ErrorCode;
import com.gdgoc.board.global.jwt.JwtProvider;
import com.gdgoc.board.member.dto.LoginRequest;
import com.gdgoc.board.member.dto.LoginResponse;
import com.gdgoc.board.member.dto.SignupRequest;
import com.gdgoc.board.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public Long signup(SignupRequest request) {
        // TODO [세션 06 · 5-3] 이메일 중복을 확인하고 BCrypt 해시를 저장합니다.
        throw new CustomException(ErrorCode.SESSION_STEP_PENDING);
    }

    public LoginResponse login(LoginRequest request) {
        // TODO [세션 06 · 5-3] 비밀번호를 검증하고 회원 ID로 토큰을 발급합니다.
        throw new CustomException(ErrorCode.SESSION_STEP_PENDING);
    }
}
