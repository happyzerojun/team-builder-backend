<div align="center">
  <img width="160" height="160" alt="Team Builder" src="images/logo.png" />
  <h1>Team Builder</h1>
  <p><strong>프로젝트 팀원을 모집하고, 기술 스택이 맞는 사람을 AI가 골라 주는 팀 빌딩 서비스입니다.</strong></p>
  <p>모집 글에 필요한 포지션과 기술 스택을 적으면, 지원자는 자기 스택으로 지원하고 팀장은 지원을 받아 팀을 꾸려요.<br/>
  프로젝트가 끝나면 팀원끼리 리뷰를 남겨요.</p>
  <p><b>개발 기간</b> : 2026.03.10 ~ 2026.06.13 &nbsp;·&nbsp; <b>팀</b> : 4명</p>
</div>

## 팀원

| 이름 | 역할 |
|---|---|
| 영준 (팀장) | 팀장으로 PR 확인과 병합, 브랜치 관리. AI 프로젝트 추천(Gemini 연동, 프롬프트), 엔티티·DB 초기 설계, 기술 스택 API, Docker Compose 인프라, Swagger, 리뷰 API, 프로필 수정 |
| 수연 | 프론트엔드. 모집글 작성·수정 화면, 메인 목록 반영, 스켈레톤 UI, 지원자 이름 표시, GitHub Actions 자동 배포 |
| 무원 | 백엔드. 신청서와 지원 로직, 지원 시 기술 스택 다중 선택, 프로필 지역과 지원 제한, 모집글·마이페이지 API |
| 준원 | 보안. 회원가입, JWT, OAuth2 소셜 로그인, 인증·인가 보강, CORS, 리뷰 API |

<sub>역할은 커밋 기록으로 확인한 내용이에요.</sub>

## 화면

> 화면 속 모집 글과 계정은 시연용 더미 데이터예요. 서비스를 로컬 Docker로 띄우고 직접 찍었어요. 화면 위쪽 서비스 이름은 TeamMatching이에요.

<table>
  <tr>
    <td align="center"><img src="images/screens/main.png" width="440" alt="메인"/><br/><sub>모집 글 목록, 검색, 기술 스택·기간 필터</sub></td>
    <td align="center"><img src="images/screens/detail.png" width="440" alt="모집 글 상세"/><br/><sub>모집 글 상세: 소개, 기간, 모임 방식, 기술 스택</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="images/screens/ai.png" width="520" alt="AI 추천"/><br/><sub>React, 1~2개월, 쇼핑몰 포트폴리오를 입력해 받은 AI 추천 결과와 매칭 점수</sub></td>
  </tr>
</table>
## 기술 스택

| 구분 | 기술 |
| :--- | :--- |
| **Frontend** | ![React](https://img.shields.io/badge/React_19-61DAFB?style=flat&logo=react&logoColor=black) ![Vite](https://img.shields.io/badge/Vite-646CFF?style=flat&logo=vite&logoColor=white) ![React Router](https://img.shields.io/badge/React_Router_7-CA4245?style=flat&logo=reactrouter&logoColor=white) ![Axios](https://img.shields.io/badge/Axios-5A29E4?style=flat&logo=axios&logoColor=white) |
| **Backend** | ![Java](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.5-6DB33F?style=flat&logo=springboot&logoColor=white) ![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat&logo=spring&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat&logo=springsecurity&logoColor=white) ![JWT](https://img.shields.io/badge/JWT-000000?style=flat&logo=jsonwebtokens&logoColor=white) ![OAuth2](https://img.shields.io/badge/OAuth2-3E75C3?style=flat) ![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat&logo=gradle&logoColor=white) ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=flat&logo=swagger&logoColor=black) |
| **AI** | ![Google Gemini](https://img.shields.io/badge/Google_Gemini-8E75B2?style=flat&logo=googlegemini&logoColor=white) |
| **Database** | ![MySQL](https://img.shields.io/badge/MySQL_8-4479A1?style=flat&logo=mysql&logoColor=white) |
| **Infrastructure** | ![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?style=flat&logo=docker&logoColor=white) |

## 주요 기능

### 1. 모집 글과 지원

- 모집 글을 쓰고 고치고 지우고, 목록에서 검색·기술 스택 태그·기간으로 걸러 봐요
- 모집 글마다 포지션별 필요 기술 스택(`ProjectPosition`, `ProjectTechStack`)을 달아요
- 지원자는 자기 기술 스택을 골라 지원하고, 지원을 취소할 수 있어요
- 팀장은 지원 목록을 보고 상태를 바꾸고, 팀원을 추가하거나 내보내요 (`/api/application`, `/api/projects/{id}/members`)

### 2. AI 프로젝트 추천

기술 스택, 기간, 하고 싶은 일(자연어)을 입력하면 맞는 모집 글을 최대 3개 골라 매칭 점수와 이유를 보여 줘요 (`POST /api/ai/recommend`).

- 먼저 DB에서 후보를 좁혀요. 기술 스택과 기간을 모두 만족하는 글을 찾고, 없으면 기간 조건을 빼고 기술 스택만으로 다시 찾아요
- 선택 없이 문장만 입력하면 기술 스택 이름·키워드 사전에서 문장과 맞는 스택을 찾아 후보를 만들어요. 그래도 없으면 최신 글 50개를 넘겨요
- 후보(최대 50개)의 ID·제목·스택·기간·내용을 Gemini에게 넘기고, JSON 배열로만 답하게 해요
- 응답에 나온 `project_id`를 DB에서 다시 조회해서, 실제로 있는 글만 결과로 돌려줘요
- 2026-06 개선: 선택한 기술 스택과 맞지 않는 글이 추천되던 문제를 고쳤어요

### 3. 로그인

- 이메일 가입·로그인은 BCrypt 암호화와 JWT로, 소셜 로그인은 Google·Kakao·Naver OAuth2로 처리해요
- 세션 없이 JWT 필터가 요청마다 인증해요 (`JwtFilter`)

### 4. 마이페이지와 리뷰

- 프로필(기술 스택, 지역 등)을 수정하고, 내가 쓴 모집 글과 지원 내역을 관리해요
- 프로젝트가 끝나면 같은 팀원에게 리뷰를 한꺼번에 남기고(`POST /api/review/bulk`), 받은 리뷰를 모아 봐요

## 구조

```mermaid
flowchart LR
  FE["frontend<br/>React 19 + Vite"] -->|"/api (JWT)"| BE["backend<br/>Spring Boot 3.5"]
  BE --> DB[("MySQL 8")]
  BE -->|"후보 모집 글 + 조건"| G["Gemini API"]
  BE --> O["Google · Kakao · Naver OAuth2"]
```

| 경로 | 내용 |
|---|---|
| `src/main/java/.../controller` | Auth, Project, Application, Review, TechStack, User, Ai |
| `src/main/java/.../service` | 서비스 로직, `AiService`가 Gemini 호출 |
| `src/main/java/.../security` | Security 설정, OAuth2 사용자 정보 변환(Google·Kakao·Naver) |
| `src/main/java/.../global` | JWT, 공통 예외 처리, 더미 데이터 로더 |
| `frontend/src` | 페이지(목록·상세·작성·지원·AI·마이페이지·리뷰), 서비스 호출, 공통 컴포넌트 |
| `docker-compose.yml` | MySQL, backend, frontend |

## API

| 영역 | 주소 |
|---|---|
| 인증 | `POST /api/auth/signup` · `POST /api/auth/login` · `GET /api/auth/me` |
| 모집 글 | `/api/projects` 조회·작성·수정·삭제, `/{id}/members`, `/{id}/status` |
| 지원 | `/api/application` 지원·취소·상태 변경, 사용자별·프로젝트별 조회 |
| 리뷰 | `/api/review/bulk`, `/api/review/received/{userId}` |
| 기술 스택 | `GET /api/tech-stacks` |
| AI | `POST /api/ai/recommend` |

전체 명세는 서버를 띄운 뒤 Swagger UI(springdoc)에서 볼 수 있어요.

## 실행

```bash
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
# 루트에 .env 파일을 만들고 DB_ROOT_PASSWORD, DB_PASSWORD, GEMINI_API_KEY를 채워요
docker compose up -d
```

- backend `8080`, MySQL `3307`(호스트 기준). 비밀값은 저장소에 두지 않고 `.env`와 `application-local.yml`에만 둬요

---

<div align="center">
  <sub>Team Builder · 팀 프로젝트</sub>
</div>
