# 本地一键启动：Redis + 后端 + 前端
# 用法: .\scripts\start-local.ps1

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot

# JDK / Maven
$env:JAVA_HOME = "D:\soft\jdk\jdk1.8.0_172"
$env:Path = "$env:JAVA_HOME\bin;D:\soft\apache-maven-3.9.6\bin;" + $env:Path

Write-Host "==> 检查 MySQL..." -ForegroundColor Cyan
$svc = Get-Service MySQL8080 -ErrorAction SilentlyContinue
if ($svc -and $svc.Status -ne "Running") {
    Start-Service MySQL8080
    Start-Sleep -Seconds 2
}

Write-Host "==> 启动 Redis (Docker)..." -ForegroundColor Cyan
docker compose -f "$Root\docker-compose.yml" up -d redis

Write-Host "==> 检查数据库 bisp_job_daily..." -ForegroundColor Cyan
$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$dbExists = & $mysql -u root -p123456 -h 127.0.0.1 -P 3306 -N -e "SHOW DATABASES LIKE 'bisp_job_daily';" 2>$null
if (-not $dbExists) {
    Write-Host "初始化数据库..." -ForegroundColor Yellow
    & "$Root\scripts\init_local_db.ps1"
}

Write-Host "==> 启动后端 (9090)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$env:JAVA_HOME='D:\soft\jdk\jdk1.8.0_172'; `$env:Path='D:\soft\jdk\jdk1.8.0_172\bin;D:\soft\apache-maven-3.9.6\bin;' + `$env:Path; cd '$Root\bisp-sv'; mvn spring-boot:run -DskipTests"

Start-Sleep -Seconds 3

Write-Host "==> 启动前端 (8888)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$Root\日报前端'; npm run dev"

Write-Host ""
Write-Host "启动命令已发出。" -ForegroundColor Green
Write-Host "  前端: http://localhost:8888" -ForegroundColor Green
Write-Host "  后端: http://localhost:9090" -ForegroundColor Green
Write-Host "  测试账号: liming / 123456" -ForegroundColor Green
