# Script Setup Otomatis Laptop Baru - Project ClassMU
# Jalankan di PowerShell pada folder induk tempat Anda ingin menyimpan kedua repo.

$ErrorActionPreference = "Stop"

Write-Host "=== 1. Cek Prasyarat Software ===" -ForegroundColor Cyan
$tools = @("git", "node", "npm")
foreach ($tool in $tools) {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
        Write-Host "[ERROR] '$tool' belum terinstall atau belum masuk PATH." -ForegroundColor Red
        exit 1
    } else {
        Write-Host "[OK] $tool ditemukan" -ForegroundColor Green
    }
}

if (Get-Command "psql" -ErrorAction SilentlyContinue) {
    Write-Host "[OK] psql (PostgreSQL) ditemukan" -ForegroundColor Green
} else {
    Write-Host "[WARN] psql belum ditemukan di PATH. Pastikan PostgreSQL terinstall untuk menjalankan API." -ForegroundColor Yellow
}

Write-Host "`n=== 2. Clone Repository GitHub ===" -ForegroundColor Cyan
if (-not (Test-Path "ProjectPAM")) {
    git clone https://github.com/dev0062/0260_ClassMU.git ProjectPAM
} else {
    Write-Host "[SKIP] Folder ProjectPAM sudah ada." -ForegroundColor Yellow
}

if (-not (Test-Path "0260_API_ClassMU")) {
    git clone https://github.com/dev0062/0260_API_ClassMU.git 0260_API_ClassMU
} else {
    Write-Host "[SKIP] Folder 0260_API_ClassMU sudah ada." -ForegroundColor Yellow
}

Write-Host "`n=== 3. Setup Backend API (0260_API_ClassMU) ===" -ForegroundColor Cyan
Push-Location "0260_API_ClassMU"
npm install
if (-not (Test-Path ".env") -and (Test-Path ".env.example")) {
    Copy-Item ".env.example" ".env"
    Write-Host "[OK] File .env dibuat dari .env.example. Sesuaikan DATABASE_URL & JWT_SECRET!" -ForegroundColor Green
}
Pop-Location

Write-Host "`n=== 4. Langkah Terakhir ===" -ForegroundColor Cyan
Write-Host "1. Buat database 'classmu_db' di PostgreSQL dan import '0260_API_ClassMU\database\schema_postgresql.sql'."
Write-Host "2. Jalankan API dengan: cd 0260_API_ClassMU; npm run dev"
Write-Host "3. Buka folder 'ProjectPAM' di Android Studio (local.properties otomatis dibuat) lalu Run/Build."
