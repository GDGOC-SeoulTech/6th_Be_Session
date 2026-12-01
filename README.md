# 6th_Be_Session

GDGoC SeoulTech 6기 BE Session. 백엔드 파트 정기 세션 자료와 멤버별 실습 코드를 모아 두는 레포입니다.

- 세션 자료 · 과제 명세: [`study_docs/`](./study_docs)
- 멤버 실습 코드: 멤버별 브랜치

## 브랜치 구조

| 브랜치 | 용도 | 누가 수정하나 |
| --- | --- | --- |
| `main` | 원본 코드(스켈레톤) + 세션 자료·과제 명세 | 코어 멤버 |
| `solution` | 세션 06 완성 코드 | 코어 멤버 |
| `yeonghong` | 영홍 실습 코드 | 영홍 |
| `mingyu` | 민규 실습 코드 | 민규 |
| `chanhaeng` | 찬행 실습 코드 | 찬행 |

- 멤버는 **본인 브랜치 하나를 9주 내내** 사용합니다. 세션 03의 게시글 CRUD 위에 세션 04 댓글, 세션 06 회원·인증을 계속 쌓아 올려 **하나의 게시판 프로젝트**를 완성합니다.
- 멤버 브랜치는 `main`에 머지하지 않습니다.
- 세션 06 완성 코드는 `solution` 브랜치에서 확인합니다. 직접 작성할 때는 `main`에서 시작하세요.

## 개발 환경

| 항목 | 버전 |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.1.1 |
| Gradle | 8.14.3 (Wrapper 포함) |
| DB | 기본 실행·테스트는 H2, 기존 MySQL은 `mysql` 프로필 |
| 라이브러리 | Spring Web MVC, Spring Data JPA, Lombok |
| 기본 패키지 | `com.gdgoc.board` |

모든 멤버가 같은 코드에서 출발하도록 `main`에는 **직전 세션까지 완성된 코드**와 이번 세션에서 작성할 자리를 표시한 `// TODO [세션 XX · 번호]` 주석이 들어 있습니다. 번호는 Notion 세션 자료의 목차 번호와 같습니다.

## 시작하기

세션 06은 JDK 17 이상으로 Gradle Wrapper를 실행할 수 있습니다. Gradle이 프로젝트에 필요한 JDK 21을 찾고, 설치되어 있지 않으면 내려받습니다. 기본 실행은 내장 H2를 사용하므로 DB와 환경변수 설정이 필요 없습니다.

```bash
git clone https://github.com/GDGOC-SeoulTech/6th_Be_Session.git
cd 6th_Be_Session
./gradlew bootRun
```

Windows PowerShell에서는 마지막 줄을 `.\gradlew.bat bootRun`으로 실행합니다. 서버가 시작되면 `http://localhost:8080/posts`에서 `200`을 확인합니다. Swagger UI는 `http://localhost:8080/swagger-ui/index.html`입니다.

`main`에는 세션에서 채울 TODO가 있습니다. 공개 조회는 바로 사용할 수 있고, 회원가입·로그인에 유효한 요청을 보내면 실습 전에는 `501`이 반환됩니다. 완성 API를 실행하려면 `git switch solution` 후 같은 명령을 실행합니다. 파일별 TODO와 Postman 요청 순서는 [세션 06 안내](./study_docs/session06/)를 참고하세요.

### 멤버 브랜치에서 이어서 실습하기

```bash
git clone https://github.com/GDGOC-SeoulTech/6th_Be_Session.git
cd 6th_Be_Session
git switch yeonghong      # 본인 브랜치 (mingyu / chanhaeng)
git merge origin/main    # 최신 수업 자료를 본인 브랜치로 가져옵니다
```

1. IntelliJ에서 레포 폴더를 Open 합니다. (Gradle 프로젝트로 자동 인식됩니다)
   - "Enable annotation processing" 알림이 뜨면 **Enable** (Lombok)
   - Project SDK와 Gradle JVM을 **JDK 21**로 맞춥니다. JDK가 없으면 IntelliJ의 Download JDK에서 21을 설치합니다.
2. 이전 세션의 데이터가 필요하면 [세션 06의 MySQL 실행 방법](./study_docs/session06/#기존-mysql-사용)을 참고해 `mysql` 프로필을 사용합니다.

> DB 비밀번호는 절대 `application.yml`에 직접 적지 마세요. 환경변수로만 넣습니다.

터미널에서 빌드·테스트하려면 (테스트는 H2를 쓰므로 MySQL 없이도 돌아갑니다):

```bash
./gradlew build      # Windows: .\gradlew.bat build
```

세션 시작 전 `./gradlew prepareSession`(Windows: `.\gradlew.bat prepareSession`)으로 의존성 다운로드와 빌드·테스트를 미리 끝낼 수 있습니다.

## 과제 진행 방법

1. 세션이 끝나면 `main`에 새 과제 명세가 올라옵니다. 본인 브랜치로 가져옵니다.
   ```bash
   git switch yeonghong
   git fetch origin
   git merge origin/main
   ```
2. [`study_docs/sessionXX/README.md`](./study_docs)의 과제 명세를 보고 구현합니다.
3. 커밋 메시지 앞에 세션 번호를 붙입니다. → `[session03] 게시글 수정 API 구현`
4. 본인 브랜치에 push 합니다. push 할 때마다 GitHub Actions가 빌드·테스트를 돌립니다.
   ```bash
   git push origin yeonghong
   ```
5. 브랜치 루트의 [`NOTES.md`](./NOTES.md)에 세션별 회고·질문을 남깁니다.

### 규칙

- **본인 브랜치에만 push 합니다.** `main`, `solution`, 다른 멤버 브랜치에는 push 하지 않습니다.
- `study_docs/` 폴더는 수정하지 않습니다. (`main`에서 받아올 때 충돌이 납니다)
- 자료의 코드를 복사·붙여넣기 하지 말고 **직접 타이핑하면서** 구현합니다.
- 막힌 부분은 `NOTES.md`의 질문 칸에 적어 주세요. 세션 때 같이 봅니다.

## 코드 비교하기

과제 마감 후에는 다른 멤버의 구현이나 예시 코드와 비교해 보세요.

```bash
git fetch origin --tags

# 이번 세션에서 내가 작성한 코드만 보기 (세션 시작 지점 태그와 비교)
git diff session03-start origin/yeonghong -- src

# 다른 멤버와 비교
git diff origin/yeonghong origin/mingyu -- src

# 예시 코드와 비교
git diff origin/solution origin/yeonghong -- src
```

GitHub에서는 `https://github.com/<org>/<repo>/compare/mingyu...yeonghong` 형태의 주소로 비교 화면을 볼 수 있습니다.

## 멤버 추가 방법 (코어 멤버용)

```bash
git switch main
git switch -c <english-name>
git push -u origin <english-name>
```

이 레포의 README 브랜치 표에 새 멤버를 추가합니다.
