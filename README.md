# Back&Pet 백엔드

Back&Pet은 목표와 할 일을 기록하고 달력에서 진행 상황을 확인하는 Windows 앱입니다. 이 저장소는 Java 17·Spring Boot 백엔드입니다. MySQL에 회원·목표·할 일을 저장하고, Redis에 재발급 토큰을 만료 시간과 함께 보관합니다. [프론트엔드 저장소](https://github.com/pomsky0130/backandpet-frontend)

## 처음 실행하기

JDK 17, Docker Desktop, Node.js/npm을 준비하세요. 작업 폴더에서 두 저장소를 나란히 받은 뒤 Docker Desktop을 켜고 실행합니다.

```powershell
git clone https://github.com/chjcod2004-art/backandpet.git backandpet-git
git clone https://github.com/pomsky0130/backandpet-frontend.git backandpet-frontend
cd backandpet-git
.\start-backandpet.ps1
```

- [로그인 화면](http://localhost:5173/?view=auth) 및 [Swagger](http://localhost:8080/swagger-ui/index.html)
- 종료는 `.\stop-backandpet.ps1`입니다. 스크립트가 시작한 서버와 프론트를 종료하고 Docker 데이터는 보관합니다.
- 자세한 폴더 구조와 로그 위치는 [통합 실행 안내](FULLSTACK_RUN.md), 요청 JSON은 [목표·할 일 API 안내](STAGE3_GUIDE.md)를 보세요.

## 지금까지 바뀐 내용

| 영역 | 변경 내용 |
| --- | --- |
| 인증 | 회원가입·로그인·재발급·로그아웃을 구현했습니다. 비밀번호는 BCrypt 해시로 저장하고, JWT Access와 Redis에 기록하는 Refresh Token을 사용합니다. |
| 목표 | 목표 생성·내 목록·상세·종료일 연장을 지원합니다. 개발 목표만 GitHub 저장소 값을 받을 수 있습니다. |
| 할 일·달력 | 할 일 등록·조회·수정·완료·삭제와 날짜별 완료율을 제공합니다. 목표와 할 일 접근 시 로그인 회원의 소유권을 확인합니다. |
| 오류·동시 수정 | 잘못된 JSON·날짜·분류는 400, 동시 수정 충돌은 409로 응답합니다. 할 일 변경 응답에 최신 버전 값을 담습니다. |
| 통합 실행 | 스크립트가 Docker·백엔드·프론트를 준비합니다. 이름이 같은 기존 MySQL·Redis는 재사용하고 없는 서비스만 생성합니다. |
| OpenAI | Gemini 설정을 OpenAI용 Spring AI로 교체했습니다. `OPENAI_API_KEY`와 선택 항목 `OPENAI_MODEL`을 환경 변수로 설정합니다. 현재 설정 단계이며 GPT 문제 생성·대사 API는 아직 연결되지 않았습니다. |

프론트의 캐릭터 성장, 장비, 운동 기록은 기기 저장소에서 관리합니다. GitHub 커밋 동기화도 현재 프론트에서 공개 저장소를 조회합니다.

## 관리자 계정 준비

새 데이터베이스에서는 백엔드를 시작하기 전에 `BACKANDPET_ADMIN_LOGIN`과 `BACKANDPET_ADMIN_PASSWORD` 환경변수를 설정하면 지정한 관리자 계정이 만들어집니다. 비밀번호는 12자 이상이고 UTF-8로 72바이트 이하여야 합니다. 처음 한 번만 생성하며, 기존 계정의 비밀번호나 권한은 바꾸지 않습니다.

관리자로 로그인하면 대시보드의 **관리자**에서 회원 번호, 아이디, 닉네임, 권한, 가입일을 조회하고 **모든 장비 체험**을 열 수 있습니다. 체험 화면의 착용 결과는 기기에 저장되는 장착 상태에 적용되지 않습니다.

## 요청 하나 따라가기

**메이플 펫 연동은 선택 기능입니다.** 서버를 시작하는 PowerShell에서 `NEXON_OPEN_API_KEY`를 환경 변수로 설정하면, 로그인 사용자가 `GET /api/pets/maple?nickname=...`로 캐릭터 이미지를 조회할 수 있습니다. 서버가 공식 이미지 주소만 반환하므로 키를 프론트에 설정하거나 커밋할 필요가 없습니다.

1. 로그인으로 받은 Access Token을 Swagger의 **Authorize**에 입력합니다.
2. `POST /api/goals`로 목표를 만들고 `goalId`를 확인합니다.
3. `POST /api/goals/{goalId}/tasks`로 할 일을 만든 뒤 `PATCH /api/tasks/{taskId}/completion`에 `{"completed":true}`를 보냅니다.
4. `GET /api/calendar?year=2026&month=12`에서 12월 예정일별 완료 건수를 확인합니다. 예시 월은 할 일의 예정일에 맞춰 바꾸면 됩니다.

코드는 `src/main/java/com/backandpet` 아래에 있습니다. `controller`가 요청을 받고, `service`가 규칙을 검사하고, `repository`가 DB에 접근합니다. `dto`는 주고받는 데이터의 모양입니다. DB 구조는 [Flyway 초기 SQL](src/main/resources/db/migration/V1__init.sql)을 확인하세요.

Java 컴파일 검사는 `.\gradlew.bat compileJava`로 실행합니다.
