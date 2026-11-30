# 정기 세션 06 | 인증과 인가

- [Notion 세션 자료](https://app.notion.com/p/3e2b0900718081e386b6e3a6085e7498)
- [실습 코드와 완성 코드 비교](https://github.com/GDGOC-SeoulTech/6th_Be_Session/compare/main...solution)

## 실행하기

```bash
git clone https://github.com/GDGOC-SeoulTech/6th_Be_Session.git
cd 6th_Be_Session
./gradlew bootRun
```

Windows PowerShell에서는 `.\gradlew.bat bootRun`을 실행합니다. Gradle을 시작할 JDK 17 이상과 첫 실행 때 의존성을 받을 인터넷 연결이 필요합니다. 프로젝트는 JDK 21로 컴파일되며, Gradle이 설치된 JDK를 찾거나 다운로드합니다.

- `GET http://localhost:8080/posts` → `200 OK`
- Swagger UI → `http://localhost:8080/swagger-ui/index.html`
- 기본 프로필은 메모리 H2를 사용합니다. 서버를 재시작하면 게시글과 회원 데이터가 초기화됩니다. JWT에 쓸 비밀키도 실행할 때 생성되므로 이전 토큰은 사용할 수 없습니다.
- 완성 코드를 실행하려면 서버를 종료하고 `git switch solution`을 실행한 뒤 같은 명령으로 다시 켭니다.

## 세션에서 작성할 코드

IntelliJ의 TODO 창에서 `TODO [세션 06`을 검색하거나, 아래 파일과 메서드를 순서대로 엽니다. `main`에서 유효한 가입·로그인 요청이 `501`을 반환하는 동안에도 공개 조회는 바로 사용할 수 있습니다.

| Notion | 파일과 메서드 | 작성할 내용 |
| --- | --- | --- |
| 5-2 | `JwtProvider.createToken()` | 회원 ID와 발급·만료 시각을 담고 HS256으로 서명 |
| 5-2 | `JwtProvider.getMemberId()` | 서명과 만료를 검증하고 `sub`에서 회원 ID 꺼내기 |
| 5-3 | `MemberService.signup()`, `login()` | BCrypt로 비밀번호 저장·검증, 로그인 성공 시 토큰 발급 |
| 6-1 | `JwtAuthenticationFilter.doFilterInternal()` | Bearer 토큰에서 확인한 회원 ID를 `SecurityContext`에 등록 |
| 6-2 | `SecurityConfig.securityFilterChain()` | JWT 필터를 인가 규칙보다 앞서 실행하도록 등록 |
| 6-3 | `PostService.create()` | 로그인한 회원을 게시글 작성자로 연결 |
| 7 | `Post.validateAuthor()` | 작성자와 요청한 회원을 비교해 수정·삭제 권한 검사 |

엔티티·DTO·컨트롤러 골격과 공개 API 규칙은 미리 작성돼 있습니다. `getMemberId()`는 토큰 검증과 회원 ID 읽기를 한 번의 파싱으로 처리합니다.

## Postman으로 확인하기

Postman의 `baseUrl`을 `http://localhost:8080`으로 설정합니다. 인증 없이 보내는 요청의 Authorization 탭은 **No Auth**로 선택합니다. 인증이 필요한 요청은 **Bearer Token**을 선택하고 변수 값을 넣습니다.

| 요청 | 토큰 | 완성 시 기대 응답 |
| --- | --- | --- |
| `POST /members/signup` | 없음 | `201` · A와 B를 각각 가입 |
| `POST /members/login` | 없음 | `200` · 각 응답의 `data.accessToken`을 `tokenA`, `tokenB`에 저장 |
| `GET /posts` | 없음 | `200` |
| `POST /posts` | 없음 | `401` |
| `POST /posts` | `{{tokenA}}` | `201` · `data.id`를 `postId`에 저장 |
| `PATCH /posts/{{postId}}` | `{{tokenB}}` | `403` · `권한이 없습니다.` |
| `PATCH /posts/{{postId}}` | `{{tokenA}}` | `200` · 제목과 내용 변경 |
| `DELETE /posts/{{postId}}` | `{{tokenB}}` | `403` |
| `DELETE /posts/{{postId}}` | `{{tokenA}}` | `204` |

가입 Body는 `{"email":"a@example.test","password":"demo-password-1234","nickname":"회원A"}`를 사용합니다. B는 이메일과 닉네임을 바꿉니다. 로그인 Body는 가입 때 쓴 `email`과 `password`를, 작성·수정 Body는 `title`과 `content`를 사용합니다. 요청 Body 형식은 **raw → JSON**입니다.

## 기존 MySQL 사용

이전에 사용한 DB로 실습할 때는 [MySQL 설치·접속 가이드](../setup/MYSQL.md)를 참고합니다. `SPRING_PROFILES_ACTIVE=mysql`과 `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`을 설정한 뒤 `bootRun`을 실행합니다. `JWT_SECRET`에는 무작위 32바이트 이상을 Base64로 인코딩한 값을 지정합니다. 예를 들어 `openssl rand -base64 32`로 생성할 수 있습니다. 기존 게시글의 작성자가 비어 있으면 완성 코드에서 해당 글의 수정·삭제는 `403`을 반환합니다.
