package com.gdgoc.board.post.controller;

import com.gdgoc.board.global.common.ApiResponse;
import com.gdgoc.board.post.dto.PostCreateRequest;
import com.gdgoc.board.post.dto.PostPageResponse;
import com.gdgoc.board.post.dto.PostResponse;
import com.gdgoc.board.post.dto.PostUpdateRequest;
import com.gdgoc.board.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> create(
            @AuthenticationPrincipal Long memberId, @Valid @RequestBody PostCreateRequest request) {
        PostResponse response = postService.create(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PostPageResponse>> findAll(
            @ParameterObject
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(postService.findAll(pageable)));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> findById(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.ok(postService.findById(postId)));
    }

    @PatchMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> update(
            @AuthenticationPrincipal Long memberId, @PathVariable Long postId,
            @Valid @RequestBody PostUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(postService.update(memberId, postId, request)));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Long memberId, @PathVariable Long postId) {
        postService.delete(memberId, postId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<ApiResponse<PostResponse>> like(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.ok(postService.like(postId)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PostResponse>>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.ok(postService.search(keyword)));
    }
}
