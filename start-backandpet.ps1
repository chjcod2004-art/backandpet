param(
    [switch]$SkipDocker
)

$ErrorActionPreference = 'Stop'

# 두 GitHub 저장소는 같은 상위 폴더에 있어야 합니다.
$backendRoot = $PSScriptRoot
$workspaceRoot = Split-Path $backendRoot -Parent
$frontendRoot = Join-Path $workspaceRoot 'backandpet-frontend\frontend'
$runtimeRoot = Join-Path $workspaceRoot '.backandpet-runtime'

if (-not (Test-Path -LiteralPath (Join-Path $backendRoot 'build.gradle'))) {
    throw "백엔드 폴더를 찾지 못했습니다: $backendRoot"
}
if (-not (Test-Path -LiteralPath (Join-Path $frontendRoot 'package.json'))) {
    throw "프론트엔드 폴더를 찾지 못했습니다: $frontendRoot"
}

New-Item -ItemType Directory -Path $runtimeRoot -Force | Out-Null

function Test-LocalUrl {
    param([string]$Url)
    try {
        $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 2
        return $response.StatusCode -ge 200 -and $response.StatusCode -lt 500
    } catch {
        return $false
    }
}

function Get-ListeningProcessId {
    param([int]$Port)
    $connection = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue |
        Select-Object -First 1
    return $connection.OwningProcess
}

if (-not $SkipDocker) {
    Write-Host '[1/4] MySQL과 Redis를 준비합니다...'
    $existingNames = @(docker ps -a --format '{{.Names}}')
    if ($LASTEXITCODE -ne 0) { throw 'Docker Desktop을 시작한 뒤 다시 실행해 주세요.' }
    # 기존 컨테이너는 그대로 사용하고 없는 서비스만 Compose로 생성합니다.
    foreach ($service in @('mysql', 'redis')) {
        $container = "backandpet-$service"
        if ($existingNames -contains $container) {
            docker start $container | Out-Null
        } else {
            docker compose -f (Join-Path $backendRoot 'docker-compose.yml') up -d --no-deps $service
        }
        if ($LASTEXITCODE -ne 0) { throw "$container 시작에 실패했습니다." }
    }
}

Write-Host '[2/4] 백엔드를 확인합니다...'
$backendAlreadyRunning = Test-LocalUrl 'http://localhost:8080/v3/api-docs'
if (-not $backendAlreadyRunning) {
    # 개발용 기본값이며 실제 배포에서는 안전한 비밀값으로 교체해야 합니다.
    if (-not $env:JWT_SECRET) { $env:JWT_SECRET = 'backandpet-local-jwt-secret-key-2026-123456' }
    if (-not $env:AES_SECRET_KEY) { $env:AES_SECRET_KEY = 'backandpet-local-aes-secret-12345' }
    if (-not $env:OPENAI_API_KEY) { $env:OPENAI_API_KEY = 'local-placeholder' }
    if (-not $env:OPENAI_MODEL) { $env:OPENAI_MODEL = 'gpt-4o-mini' }
    if (-not $env:GITHUB_CLIENT_ID) { $env:GITHUB_CLIENT_ID = 'not-used-yet' }
    if (-not $env:GITHUB_CLIENT_SECRET) { $env:GITHUB_CLIENT_SECRET = 'not-used-yet' }
    $env:GRADLE_USER_HOME = Join-Path $workspaceRoot '.gradle-cache'

    $backendOut = Join-Path $runtimeRoot 'backend.log'
    $backendErr = Join-Path $runtimeRoot 'backend-error.log'
    $backendCommand = "Set-Location -LiteralPath '$backendRoot'; .\gradlew.bat bootRun --console=plain"
    $backendProcess = Start-Process -FilePath 'powershell.exe' `
        -ArgumentList '-NoProfile', '-Command', $backendCommand `
        -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput $backendOut -RedirectStandardError $backendErr
    $backendReady = $false
    for ($attempt = 0; $attempt -lt 90; $attempt++) {
        Start-Sleep -Seconds 1
        if (Test-LocalUrl 'http://localhost:8080/v3/api-docs') {
            $backendReady = $true
            break
        }
    }
    if (-not $backendReady) {
        throw "백엔드가 시작되지 않았습니다. 로그를 확인하세요: $backendErr"
    }
    $backendListenerPid = Get-ListeningProcessId 8080
    if ($backendListenerPid) {
        Set-Content -LiteralPath (Join-Path $runtimeRoot 'backend.pid') -Value $backendListenerPid
    }
} else {
    Write-Host '      이미 실행 중인 8080 백엔드를 사용합니다.'
}

Write-Host '[3/4] 프론트엔드를 준비합니다...'
if (-not (Test-Path -LiteralPath (Join-Path $frontendRoot 'node_modules'))) {
    Push-Location $frontendRoot
    try { npm ci } finally { Pop-Location }
}

$frontendAlreadyRunning = Test-LocalUrl 'http://localhost:5173'
if (-not $frontendAlreadyRunning) {
    $frontendOut = Join-Path $runtimeRoot 'frontend.log'
    $frontendErr = Join-Path $runtimeRoot 'frontend-error.log'
    $frontendCommand = "Set-Location -LiteralPath '$frontendRoot'; npm run dev"
    $frontendProcess = Start-Process -FilePath 'powershell.exe' `
        -ArgumentList '-NoProfile', '-Command', $frontendCommand `
        -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput $frontendOut -RedirectStandardError $frontendErr
    $frontendReady = $false
    for ($attempt = 0; $attempt -lt 60; $attempt++) {
        Start-Sleep -Seconds 1
        # Vite가 5173 포트를 열었는지 확인합니다. Electron 창의 연결 상태와 무관하게 판단할 수 있습니다.
        if (Get-ListeningProcessId 5173) {
            $frontendReady = $true
            break
        }
    }
    if (-not $frontendReady) {
        throw "프론트엔드가 시작되지 않았습니다. 로그를 확인하세요: $frontendErr"
    }
    $frontendListenerPid = Get-ListeningProcessId 5173
    if ($frontendListenerPid) {
        Set-Content -LiteralPath (Join-Path $runtimeRoot 'frontend.pid') -Value $frontendListenerPid
    }
} else {
    Write-Host '      이미 실행 중인 5173 프론트엔드를 사용합니다.'
}

Write-Host '[4/4] Back&Pet 통합 실행이 완료됐습니다.' -ForegroundColor Green
Write-Host '      백엔드 API: http://localhost:8080/swagger-ui/index.html'
Write-Host '      프론트 화면: http://localhost:5173/?view=auth'
Write-Host "      실행 로그: $runtimeRoot"
Write-Host "      종료 명령: $backendRoot\stop-backandpet.ps1"
