# Keep the local Care Guide service running while this Windows user is signed in.
$ErrorActionPreference = 'Stop'
$serviceDirectory = (Resolve-Path (Join-Path $PSScriptRoot '..\ai-service')).Path
$python = Join-Path $serviceDirectory 'venv\Scripts\python.exe'
Set-Location $serviceDirectory

while ($true) {
    try {
        $health = Invoke-RestMethod -Uri 'http://127.0.0.1:8000/api/triage/health' -TimeoutSec 3
        if ($health.status -eq 'UP' -and $health.service -eq 'medicore-ai-service') {
            Start-Sleep -Seconds 15
            continue
        }
    } catch {
        # The service is not responding; start it below.
    }

    if (Test-Path -LiteralPath $python) {
        & $python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
    }
    Start-Sleep -Seconds 15
}
