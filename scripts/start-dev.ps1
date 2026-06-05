# 日报项目本地开发启动脚本
# 依赖：MySQL(3306/bisp_job_daily)、Redis(6379)、Java 8+、Node 16+

$ErrorActionPreference = "Stop"
$Root = Split-Path $PSScriptRoot -Parent

Write-Host "==> 启动 Redis (Docker)..." -ForegroundColor Cyan
docker compose -f "$Root\docker-compose.yml" up -d redis 2>$null
if ($LASTEXITCODE -ne 0) { Write-Warning "Redis 启动失败，请确认 Docker 已运行" }

$javaCandidates = @(
    $env:JAVA_HOME,
    "C:\Program Files\Java\jdk1.8.0_311",
    "C:\Program Files\Java\jre1.8.0_311"
) | Where-Object { $_ -and (Test-Path "$_\bin\java.exe") } | Select-Object -First 1

if (-not $javaCandidates) {
    Write-Error "未找到 Java，请安装 JDK 8 并设置 JAVA_HOME"
}
$java = Join-Path $javaCandidates "bin\java.exe"
$jar = "$Root\bisp-sv\target\gzrb-sv.jar"

if (-not (Test-Path $jar)) {
    Write-Error "后端 JAR 不存在: $jar`n请先在 bisp-sv 目录执行: mvn package -DskipTests -Pdev"
}

Write-Host "==> 启动后端 (9090)..." -ForegroundColor Cyan
$backend = Start-Process -FilePath $java -ArgumentList @(
    "-Dfile.encoding=UTF-8",
    "-jar", $jar
) -WorkingDirectory "$Root\bisp-sv" -PassThru -WindowStyle Minimized
Write-Host "    PID: $($backend.Id)"

Write-Host "==> 启动前端 (8888)..." -ForegroundColor Cyan
$frontend = Start-Process -FilePath "cmd.exe" -ArgumentList @(
    "/c", "cd /d `"$Root\日报前端`" && npm run dev"
) -PassThru -WindowStyle Minimized
Write-Host "    PID: $($frontend.Id)"

Write-Host ""
Write-Host "服务地址:" -ForegroundColor Green
Write-Host "  前端: http://localhost:8888"
Write-Host "  后端: http://localhost:9090"
Write-Host "  Redis: 127.0.0.1:6379 (密码 123456)"
Write-Host "  MySQL: 127.0.0.1:3306 / bisp_job_daily"
Write-Host ""
Write-Host "初始化数据库(如需): mysql -uroot -p < `"$Root\scripts\bisp_job_daily_init.sql`""
