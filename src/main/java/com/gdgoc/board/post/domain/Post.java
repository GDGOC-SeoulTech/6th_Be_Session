package com.gdgoc.board.post.domain;

import com.gdgoc.board.global.common.BaseEntity;
import com.gdgoc.board.global.exception.CustomException;
import com.gdgoc.board.global.exception.ErrorCode;
import com.gdgoc.board.member.domain.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private int likeCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member author;

    public Post(String title, String content) {
        this(title, content, null);
    }

    public Post(String title, String content, Member author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    public void validateAuthor(Long memberId) {
        // TODO [세션 06 · 7] 작성자가 없거나 요청한 회원과 다르면 FORBIDDEN 응답을 보냅니다.
        throw new CustomException(ErrorCode.SESSION_STEP_PENDING);
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public void like() {
        this.likeCount++;
    }
}
