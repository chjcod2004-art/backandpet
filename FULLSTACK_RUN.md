# Back&Pet 프론트엔드 + 백엔드 통합 실행

## 가장 간단한 실행 방법

PowerShell에서 아래 작업공간으로 이동합니다.

```powershell
cd C:\Users\chjco\.codex\.chatgpt-projects\g-p-6b0fab8c43088191a87284d35ecd9b72
```

백엔드 저장소로 이동합니다.

```powershell
cd .\backandpet-git
```

처음 실행하거나 MySQL·Redis까지 함께 켤 때:

```powershell
.\start-backandpet.ps1
```

Docker가 이미 실행 중이라면:

```powershell
.\start-backandpet.ps1 -SkipDocker
```

실행 후 주소:

- Electron/Vite 로그인 화면: http://localhost:5173/?view=auth
- Swagger API 문서: http://localhost:8080/swagger-ui/index.html

종료:

```powershell
.\stop-backandpet.ps1
```

## 폴더 구성

```text
작업공간
├─ backandpet-git                 # 백엔드 GitHub 저장소
├─ backandpet-frontend
│  └─ frontend                    # Electron + React 프론트엔드
│  ├─ start-backandpet.ps1        # 통합 실행
│  └─ stop-backandpet.ps1         # 실행한 앱 종료
└─ .backandpet-runtime            # 실행 로그와 PID(실행 시 자동 생성)
```

## 실제로 연결된 기능

- 회원가입과 로그인
- Access Token 자동 첨부 및 Refresh Token 재발급
- 목표 생성·목록 조회·7일 연장
- 할 일 생성·수정·삭제·완료/완료 취소
- 월간 캘린더 달성 현황

## 문제가 생겼을 때 확인할 로그

```powershell
Get-Content ..\.backandpet-runtime\backend-error.log -Tail 100
Get-Content ..\.backandpet-runtime\frontend-error.log -Tail 100
```

8080 포트가 이미 사용 중이면 실행 스크립트는 기존 Back&Pet 백엔드를 그대로 사용합니다. 5173 포트가 이미 사용 중이면 기존 프론트엔드를 사용합니다.
