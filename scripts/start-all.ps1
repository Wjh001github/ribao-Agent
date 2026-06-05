# 本地完整启动：MySQL 检查 → Redis → Ollama → OpenClaw → ribao 后端 → ribao 前端
# 用法:
#   .\scripts\start-all.ps1           # 含 AI
#   .\scripts\start-all.ps1 -SkipAI   # 仅 ribao + Redis

param(
    [switch]$SkipAI,
    [string]$OpenClawRepo = 'D:\soft\openclaw\repo',
    [string]$JavaExe = ''
)

$ErrorActionPreference = 'Continue'
$Root = Split-Path $PSScriptRoot -Parent

function Test-PortListen([int]$Port) {
    $c = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    return [bool]$c
}

function Wait-HttpOk([string]$Url, [int]$Seconds = 30) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $code = curl.exe -s -o NUL -w '%{http_code}' $Url 2>$null
            if ($code -and $code -ne '000') { return $true }
        } catch { }
        Start-Sleep -Seconds 2
    }
    return $false
}

Write-Host '========================================' -ForegroundColor Cyan
Write-Host ' ribao 本地完整启动' -ForegroundColor Cyan
Write-Host '========================================' -ForegroundColor Cyan

# --- MySQL ---
Write-Host "`n[1/6] MySQL (3306)..." -ForegroundColor Cyan
$mysqlSvc = Get-Service MySQL8080 -ErrorAction SilentlyContinue
if ($mysqlSvc -and $mysqlSvc.Status -ne 'Running') {
    Start-Service MySQL8080
    Start-Sleep -Seconds 2
}
$mysqlBin = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
if (Test-Path $mysqlBin) {
    $db = & $mysqlBin -u root -p123456 -h 127.0.0.1 -P 3306 -N -e "SHOW DATABASES LIKE 'bisp_job_daily';" 2>$null
    if (-not $db) {
        Write-Host '  库不存在，执行 init_local_db.ps1 ...' -ForegroundColor Yellow
        & "$Root\scripts\init_local_db.ps1"
    } else {
        Write-Host '  bisp_job_daily 已存在' -ForegroundColor Green
    }
} else {
    Write-Host '  未找到 mysql.exe，请确认 MySQL 已安装并在 3306 运行' -ForegroundColor Yellow
}

# --- Redis ---
Write-Host "`n[2/6] Redis (6379)..." -ForegroundColor Cyan
docker compose -f "$Root\docker-compose.yml" up -d redis 2>&1 | Out-Null
if (Test-PortListen 6379) { Write-Host '  Redis 已监听' -ForegroundColor Green }
else { Write-Host '  Redis 未就绪，请检查 Docker' -ForegroundColor Yellow }

if (-not $SkipAI) {
    # --- Ollama ---
    Write-Host "`n[3/6] Ollama (11434)..." -ForegroundColor Cyan
    docker start ollama 2>&1 | Out-Null
    if (Wait-HttpOk 'http://127.0.0.1:11434/api/tags' 25) {
        Write-Host '  Ollama 正常' -ForegroundColor Green
    } else {
        Write-Host '  Ollama 未响应，助手可能不可用' -ForegroundColor Yellow
    }

    # --- OpenClaw ---
    Write-Host "`n[4/6] OpenClaw Gateway (18789)..." -ForegroundColor Cyan
    if (Test-Path $OpenClawRepo) {
        Push-Location $OpenClawRepo
        $env:OPENCLAW_CONFIG_DIR = 'D:/soft/openclaw/config'
        $env:OPENCLAW_WORKSPACE_DIR = 'D:/soft/openclaw/workspace'
        $env:OPENCLAW_AUTH_PROFILE_SECRET_DIR = 'D:/soft/openclaw/config/auth-secrets'
        docker compose up -d openclaw-gateway 2>&1 | Out-Null
        Pop-Location
        if (Wait-HttpOk 'http://127.0.0.1:18789/healthz' 40) {
            Write-Host '  OpenClaw 正常' -ForegroundColor Green
        } else {
            Write-Host '  OpenClaw 未就绪' -ForegroundColor Yellow
        }
    } else {
        Write-Host "  跳过：未找到 $OpenClawRepo" -ForegroundColor Yellow
    }
} else {
    Write-Host "`n[3-4/6] 已跳过 Ollama / OpenClaw (-SkipAI)" -ForegroundColor DarkGray
}

# --- Backend ---
Write-Host "`n[5/6] 后端 (9090)..." -ForegroundColor Cyan
$jar = "$Root\bisp-sv\target\gzrb-sv.jar"
if (-not (Test-Path $jar)) {
    Write-Host "  JAR 不存在: $jar" -ForegroundColor Red
    Write-Host '  请先: cd bisp-sv && mvn package -Pdev -DskipTests' -ForegroundColor Yellow
} elseif (Test-PortListen 9090) {
    Write-Host '  9090 已被占用，假定后端已在运行' -ForegroundColor Yellow
} else {
    if (-not $JavaExe) {
        foreach ($c in @($env:JAVA_HOME, 'C:\Program Files\Java\jre1.8.0_311', 'D:\soft\jdk\jdk1.8.0_172')) {
            if ($c -and (Test-Path "$c\bin\java.exe")) { $JavaExe = "$c\bin\java.exe"; break }
        }
    }
    if (-not $JavaExe -or -not (Test-Path $JavaExe)) {
        Write-Host '  未找到 java.exe' -ForegroundColor Red
    } else {
        Start-Process -FilePath $JavaExe -ArgumentList '-Dfile.encoding=UTF-8', '-jar', $jar `
            -WorkingDirectory "$Root\bisp-sv" -WindowStyle Minimized | Out-Null
        Start-Sleep -Seconds 12
        if (Test-PortListen 9090) { Write-Host '  后端已启动' -ForegroundColor Green }
        else { Write-Host '  后端启动可能失败，查看 bisp-sv 日志' -ForegroundColor Yellow }
    }
}

# --- Frontend ---
Write-Host "`n[6/6] 前端 (8888)..." -ForegroundColor Cyan
if (Test-PortListen 8888) {
    Write-Host '  8888 已被占用，假定前端已在运行' -ForegroundColor Yellow
} else {
    Start-Process cmd.exe -ArgumentList '/c', "cd /d `"$Root\日报前端`" && npm run dev" -WindowStyle Minimized | Out-Null
    Start-Sleep -Seconds 6
    if (Test-PortListen 8888) { Write-Host '  前端已启动' -ForegroundColor Green }
    else { Write-Host '  前端启动中，请稍候打开 http://localhost:8888' -ForegroundColor Yellow }
}

Write-Host "`n----------------------------------------" -ForegroundColor Green
Write-Host ' 前端:  http://localhost:8888' -ForegroundColor Green
Write-Host ' 后端:  http://localhost:9090' -ForegroundColor Green
Write-Host ' 账号:  zhangwei / 123456' -ForegroundColor Green
if (-not $SkipAI) {
    Write-Host ' OpenClaw: http://127.0.0.1:18789' -ForegroundColor Green
}
Write-Host ' 详情:  docs/STARTUP.md' -ForegroundColor Green
Write-Host '----------------------------------------' -ForegroundColor Green
