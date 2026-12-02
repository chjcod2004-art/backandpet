$ErrorActionPreference = 'Stop'

$workspaceRoot = Split-Path $PSScriptRoot -Parent
$runtimeRoot = Join-Path $workspaceRoot '.backandpet-runtime'

foreach ($name in @('frontend', 'backend')) {
    $pidFile = Join-Path $runtimeRoot "$name.pid"
    if (-not (Test-Path -LiteralPath $pidFile)) { continue }

    $processId = [int](Get-Content -LiteralPath $pidFile -Raw)
    $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
    if ($process) {
        # 시작 스크립트가 기록한 정확한 서버 PID와 그 하위 프로세스만 종료합니다.
        taskkill /PID $processId /T /F | Out-Null
        Write-Host "$name 프로세스를 종료했습니다. (PID $processId)"
    }
    Remove-Item -LiteralPath $pidFile -Force
}

Write-Host 'MySQL과 Redis 데이터는 보존을 위해 계속 실행됩니다.'
Write-Host 'Docker도 멈추려면: docker stop backandpet-mysql backandpet-redis'
