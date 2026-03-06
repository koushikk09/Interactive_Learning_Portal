$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$exe = Join-Path $scriptDir "bin\\livekit-server.exe"

if (-not (Test-Path $exe)) {
  Write-Error "livekit-server.exe not found at $exe"
}

$existing = netstat -ano | Select-String ":7880" | Where-Object { $_.ToString() -match "LISTENING" } | Select-Object -First 1
if ($existing) {
  $portPid = ($existing.ToString().Trim() -split '\s+')[-1]
  Write-Host "LiveKit already running on :7880 (PID $portPid)"
  exit 0
}

Start-Process -FilePath $exe -ArgumentList @("--dev", "--bind", "127.0.0.1", "--udp-port", "50000-50100") -WindowStyle Hidden | Out-Null
Start-Sleep -Seconds 2

$started = netstat -ano | Select-String ":7880" | Where-Object { $_.ToString() -match "LISTENING" } | Select-Object -First 1
if (-not $started) {
  Write-Error "LiveKit did not start on :7880"
}

$portPid = ($started.ToString().Trim() -split '\s+')[-1]
Write-Host "LiveKit started on :7880 (PID $portPid)"
