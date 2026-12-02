# Back&Pet 3단계 백엔드 적용 안내

이번 단계에서 구현한 범위는 `목표 + 투두리스트 + 월간 캘린더`입니다.

## 1. 추가된 패키지

- `domain/goal`: 목표 엔티티, enum, DTO, Repository, Service, Controller
- `domain/task`: 할 일 엔티티, enum, DTO, Repository, Service, Controller
- `global/exception/ErrorCode.java`: 목표·할 일·캘린더 오류 코드 추가

## 2. 프론트엔드에서 사용할 enum 값

목표 카테고리 `GoalCategory`

- `STUDY`: 공부
- `EXERCISE`: 운동
- `LIFE`: 생활
- `DEV`: 개발

할 일 태그 `TaskTag`

- `STUDY`: 공부
- `EXERCISE`: 운동
- `DEV`: 개발
- `LIFE`: 생활
- `REST_GAME`: 휴식·게임

## 3. API 호출 순서

모든 요청에는 로그인 응답으로 받은 Access Token을 넣어야 합니다.

```http
Authorization: Bearer {accessToken}
Content-Type: application/json
```

### 목표 생성

`POST /api/goals`

```json
{
  "title": "Spring Boot 프로젝트 완성",
  "category": "DEV",
  "githubRepo": "chjcod2004-art/backandpet",
  "startDate": "2026-12-02",
  "endDate": "2026-12-20"
}
```

`githubRepo`는 `category`가 `DEV`일 때만 보낼 수 있습니다. 다른 카테고리에서 보내면 400 오류가 반환됩니다.

### 내 목표 목록/상세

```http
GET /api/goals
GET /api/goals/{goalId}
```

### 목표 기간 연장

`PATCH /api/goals/{goalId}/extend`

```json
{
  "days": 7
}
```

한 번에 1일부터 365일까지 연장할 수 있습니다.

### 할 일 등록

`POST /api/goals/{goalId}/tasks`

```json
{
  "title": "Goal API 작성하기",
  "tag": "DEV",
  "dueDate": "2026-12-02"
}
```

### 목표별 할 일 조회

```http
GET /api/goals/{goalId}/tasks
GET /api/goals/{goalId}/tasks?date=2026-12-02
```

첫 번째 주소는 해당 목표의 전체 할 일을, 두 번째 주소는 선택한 날짜의 할 일만 반환합니다.

### 할 일 수정

`PUT /api/tasks/{taskId}`

```json
{
  "title": "Goal API와 테스트 작성하기",
  "tag": "DEV",
  "dueDate": "2026-12-03"
}
```

### 완료 체크/취소

`PATCH /api/tasks/{taskId}/completion`

```json
{
  "completed": true
}
```

완료 취소는 `false`를 보냅니다. 같은 값을 여러 번 보내도 완료 상태가 반대로 뒤집히지 않습니다. 4단계에서 이 API에 펫 경험치·스탯·활동 기록·SSE를 한 트랜잭션으로 연결하면 됩니다.

### 할 일 삭제

```http
DELETE /api/tasks/{taskId}
```

### 월간 캘린더 집계

```http
GET /api/calendar?year=2026&month=12
```

응답의 `days`에는 할 일이 있는 날짜별 `totalCount`, `completedCount`, `completionRate`가 들어갑니다. 프론트 달력의 빈 날짜는 화면에서 빈 칸으로 표시하면 됩니다.

## 4. 실행 및 확인

1. 프로젝트 폴더에서 `docker compose up -d`로 MySQL과 Redis를 실행합니다.
2. 환경 변수 `JWT_SECRET`, `AES_SECRET_KEY`, `GEMINI_API_KEY`, `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`을 설정합니다.
3. Windows에서는 `gradlew.bat bootRun`을 실행합니다.
4. `http://localhost:8080/swagger-ui/index.html`에서 회원가입 → 로그인 순으로 호출합니다.
5. Swagger 오른쪽 위 `Authorize`에 Access Token을 입력한 뒤 위 API를 순서대로 확인합니다.

## 5. 보안상 중요한 처리

- 목표/할 일 조회·수정·삭제 시 URL의 ID만 믿지 않고 로그인 회원의 ID를 함께 비교합니다.
- 따라서 다른 회원의 `goalId` 또는 `taskId`를 알아도 접근할 수 없습니다.
- 할 일 엔티티의 `@Version`은 4단계의 중복 완료/경험치 적립 방어에 그대로 사용됩니다.
