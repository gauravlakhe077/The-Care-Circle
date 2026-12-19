#!/usr/bin/env pwsh
# TruthEngine Quick Start Script

Write-Host "=" -ForegroundColor Cyan -NoNewline
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "TruthEngine Quick Start" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

$root = $PSScriptRoot

# Check Python
Write-Host "Checking Python..." -ForegroundColor Yellow
try {
    $pythonVersion = python --version 2>&1
    Write-Host "✓ Found: $pythonVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Python not found. Install Python 3.10+ first." -ForegroundColor Red
    exit 1
}

# Check Node.js
Write-Host "Checking Node.js..." -ForegroundColor Yellow
try {
    $nodeVersion = node --version 2>&1
    Write-Host "✓ Found: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Node.js not found. Install Node.js 18+ first." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Setting Up Backend" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Backend setup
Set-Location "$root\backend"

if (!(Test-Path "venv")) {
    Write-Host "Creating virtual environment..." -ForegroundColor Yellow
    python -m venv venv
    Write-Host "✓ Virtual environment created" -ForegroundColor Green
}

Write-Host "Activating virtual environment..." -ForegroundColor Yellow
& "$root\backend\venv\Scripts\Activate.ps1"

Write-Host "Installing dependencies (this may take a few minutes)..." -ForegroundColor Yellow
pip install -r requirements.txt -q
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Dependencies installed" -ForegroundColor Green
} else {
    Write-Host "⚠ Some dependencies may have failed. Check requirements.txt" -ForegroundColor Yellow
}

Write-Host "Initializing database and seeding demo data..." -ForegroundColor Yellow
python scripts\init_db.py
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Database initialized with demo scenario" -ForegroundColor Green
} else {
    Write-Host "✗ Database initialization failed" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Setting Up Frontend" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

Set-Location "$root\frontend"

Write-Host "Installing npm packages (this may take a few minutes)..." -ForegroundColor Yellow
npm install
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ npm packages installed" -ForegroundColor Green
} else {
    Write-Host "✗ npm install failed" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "To start TruthEngine:" -ForegroundColor White
Write-Host ""
Write-Host "1. Backend (in one terminal):" -ForegroundColor Yellow
Write-Host "   cd backend" -ForegroundColor Gray
Write-Host "   .\venv\Scripts\Activate.ps1" -ForegroundColor Gray
Write-Host "   uvicorn app.main:app --reload --port 8000" -ForegroundColor Gray
Write-Host ""
Write-Host "2. Frontend (in another terminal):" -ForegroundColor Yellow
Write-Host "   cd frontend" -ForegroundColor Gray
Write-Host "   npm run dev" -ForegroundColor Gray
Write-Host ""
Write-Host "Then open: http://localhost:3000" -ForegroundColor Cyan
Write-Host ""
Write-Host "Demo Scenario:" -ForegroundColor Yellow
Write-Host "- Click 'Run Demo Scenario' in the Ask & Verify tab" -ForegroundColor Gray
Write-Host "- See claims verified against university reimbursement policy" -ForegroundColor Gray
Write-Host ""
Write-Host "API Docs: http://localhost:8000/docs" -ForegroundColor Cyan
Write-Host ""
Write-Host "To run tests:" -ForegroundColor Yellow
Write-Host "   cd backend" -ForegroundColor Gray
Write-Host "   pytest tests/ -v" -ForegroundColor Gray
Write-Host ""
Write-Host "To run evaluation:" -ForegroundColor Yellow
Write-Host "   cd backend" -ForegroundColor Gray
Write-Host "   python scripts\run_evaluation.py" -ForegroundColor Gray
Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan

Set-Location $root
