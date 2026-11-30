package com.gdgoc.board;

import com.gdgoc.board.member.repository.MemberRepository;
import com.gdgoc.board.post.domain.Post;
import com.gdgoc.board.post.repository.PostRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Session06SecurityTests {

    private static final String PASSWORD = "demo-password-1234";
    private static final String POST_BODY = """
            {"title":"세션 06","content":"작성자 권한 확인"}
            """;
    private static final String EDIT_BODY = """
            {"title":"수정된 제목","content":"작성자가 수정한 내용"}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void publicReadsAndProtectedWritesAreDifferent() throws Exception {
        mvc.perform(get("/posts")).andExpect(status().isOk());

        mvc.perform(post("/posts").contentType(MediaType.APPLICATION_JSON).content(POST_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));

        mvc.perform(post("/posts").header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON).content(POST_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signupHashesPasswordAndOnlyTheAuthorCanModifyOrDeleteThePost() throws Exception {
        String authorEmail = "author@example.test";
        String author = signupAndLogin(authorEmail);
        String otherMember = signupAndLogin("other@example.test");
        String storedPassword = memberRepository.findByEmail(authorEmail).orElseThrow().getPassword();
        assertThat(storedPassword).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, storedPassword)).isTrue();

        String created = mvc.perform(post("/posts").header(HttpHeaders.AUTHORIZATION, author)
                        .contentType(MediaType.APPLICATION_JSON).content(POST_BODY))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number postId = JsonPath.read(created, "$.data.id");
        assertThat(postRepository.findById(postId.longValue()).orElseThrow().getAuthor().getId())
                .isEqualTo(memberRepository.findByEmail(authorEmail).orElseThrow().getId());

        mvc.perform(patch("/posts/{postId}", postId).header(HttpHeaders.AUTHORIZATION, otherMember)
                        .contentType(MediaType.APPLICATION_JSON).content(EDIT_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("권한이 없습니다."));

        mvc.perform(delete("/posts/{postId}", postId).header(HttpHeaders.AUTHORIZATION, otherMember))
                .andExpect(status().isForbidden());

        mvc.perform(patch("/posts/{postId}", postId).header(HttpHeaders.AUTHORIZATION, author)
                        .contentType(MediaType.APPLICATION_JSON).content(EDIT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("수정된 제목"));

        mvc.perform(delete("/posts/{postId}", postId).header(HttpHeaders.AUTHORIZATION, author))
                .andExpect(status().isNoContent());
        mvc.perform(get("/posts/{postId}", postId)).andExpect(status().isNotFound());
    }

    @Test
    void existingPostsWithoutAuthorsCanBeReadButCannotBeUpdated() throws Exception {
        Long postId = postRepository.save(new Post("이전 게시글", "작성자가 없는 글")).getId();
        String member = signupAndLogin("legacy-test@example.test");

        mvc.perform(get("/posts/{postId}", postId)).andExpect(status().isOk());
        mvc.perform(patch("/posts/{postId}", postId).header(HttpHeaders.AUTHORIZATION, member)
                        .contentType(MediaType.APPLICATION_JSON).content(EDIT_BODY))
                .andExpect(status().isForbidden());
    }

    private String signupAndLogin(String email) throws Exception {
        mvc.perform(post("/members/signup").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","password":"%s","nickname":"실습 회원"}
                """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated());

        String response = mvc.perform(post("/members/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","password":"%s"}
                """.formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(response, "$.data.accessToken");
        return "Bearer " + token;
    }
}
