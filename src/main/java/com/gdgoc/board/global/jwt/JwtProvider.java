package com.gdgoc.board.global.jwt;

import com.gdgoc.board.global.exception.CustomException;
import com.gdgoc.board.global.exception.ErrorCode;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Optional;

@Component
public class JwtProvider {

    private final SecretKey key;
    private final JwtParser parser;
    private final long expirationMs;

    public JwtProvider(@Value("${jwt.secret:}") String secret,
                       @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = secret.isBlank() ? Jwts.SIG.HS256.key().build() : decodeKey(secret);
        this.parser = Jwts.parser()
                .verifyWith(key)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .zip().clear().and()
                .build();
        this.expirationMs = expirationMs;
    }

    public String createToken(Long memberId) {
        // TODO [세션 06 · 5-2] 회원 ID, 발급 시각, 만료 시각을 담고 HS256으로 서명합니다.
        throw new CustomException(ErrorCode.SESSION_STEP_PENDING);
    }

    public Optional<Long> getMemberId(String token) {
        // TODO [세션 06 · 5-2] 서명과 만료를 검증한 뒤 sub에서 양수 회원 ID를 읽습니다.
        // 검증 실패 시 빈 Optional을 반환합니다.
        return Optional.empty();
    }

    private static SecretKey decodeKey(String secret) {
        byte[] bytes = Decoders.BASE64.decode(secret);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET은 Base64 디코딩 후 32바이트 이상이어야 합니다.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
