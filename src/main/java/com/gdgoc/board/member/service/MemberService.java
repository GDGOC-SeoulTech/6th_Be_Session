package com.gdgoc.board.member.service;

import com.gdgoc.board.global.exception.CustomException;
import com.gdgoc.board.global.exception.ErrorCode;
import com.gdgoc.board.global.jwt.JwtProvider;
import com.gdgoc.board.member.domain.Member;
import com.gdgoc.board.member.dto.LoginRequest;
import com.gdgoc.board.member.dto.LoginResponse;
import com.gdgoc.board.member.dto.SignupRequest;
import com.gdgoc.board.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private static final int MAX_BCRYPT_BYTES = 72;

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public Long signup(SignupRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
            throw new CustomException(ErrorCode.PASSWORD_TOO_LONG);
        }
        if (memberRepository.existsByEmail(request.email())) {
            throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        try {
            return memberRepository.saveAndFlush(new Member(request.email(), encodedPassword, request.nickname()))
                    .getId();
        } catch (DataIntegrityViolationException exception) {
            // 동시에 같은 이메일로 가입해도 DB의 유일성 제약을 같은 응답으로 처리합니다.
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && violation.getConstraintName() != null
                    && violation.getConstraintName().toLowerCase(Locale.ROOT).contains("uk_members_email")) {
                throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
            }
            throw exception;
        }
    }

    public LoginResponse login(LoginRequest request) {
        Member member = memberRepository.findByEmail(request.email())
                .orElseThrow(() -> new CustomException(ErrorCode.LOGIN_FAILED));
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES
                || !passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new CustomException(ErrorCode.LOGIN_FAILED);
        }
        return new LoginResponse(jwtProvider.createToken(member.getId()));
    }
}
