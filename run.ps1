# AI Course Startup Script
$ErrorActionPreference = "Continue"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  AI Learning System Starting..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

Write-Host ""
Write-Host "[1/2] Starting Backend..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$ScriptDir\backend'; java -jar target\ai-course-backend-1.0.0.jar" -WindowStyle Normal

Write-Host ""
Write-Host "[2/2] Starting Frontend..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$ScriptDir\frontend'; npm run serve" -WindowStyle Normal

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Services starting, check new windows" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Backend: http://localhost:8080/api" -ForegroundColor White
Write-Host "  Frontend: http://localhost:8081" -ForegroundColor White
Write-Host ""
Write-Host "  Test Account: admin / 123456" -ForegroundColor Gray
Write-Host ""
Start-Sleep 3