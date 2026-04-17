# PostgreSQL ile calistirir. Once bu klasorde: docker compose up -d
Set-Location $PSScriptRoot
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Warning "Docker bulunamadi. PostgreSQL icin Docker Desktop kurun veya veritabanini elle baslatin."
}
Write-Host "PostgreSQL (Docker): docker compose up -d  -> JDBC localhost:5435/stok_takip_db" -ForegroundColor Cyan
mvn spring-boot:run "-Dmaven.test.skip=true"
