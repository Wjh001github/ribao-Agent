# bisp_job_daily 数据库恢复脚本
# 用法: 在 PowerShell 中执行
#   cd D:\Java\ribao\scripts
#   .\restore_bisp_job_daily.ps1 -MySqlPassword "你的root密码"
#
# 可选参数:
#   -MySqlPassword   本地 MySQL root 密码（必填）
#   -SkipSchema      跳过建库建表（仅导入数据）
#   -DataFile        指定数据 SQL 文件路径
#   -FromTestServer  尝试从测试环境 10.218.34.25 拉取全库（需内网/VPN）

param(
    [Parameter(Mandatory = $true)]
    [string]$MySqlPassword,

    [switch]$SkipSchema,
    [string]$DataFile = "",
    [switch]$FromTestServer
)

$ErrorActionPreference = "Stop"
$MysqlBin = "C:\Program Files\MySQL\MySQL Server 8.0\bin"
$Mysql    = Join-Path $MysqlBin "mysql.exe"
$Mysqldump = Join-Path $MysqlBin "mysqldump.exe"
$SchemaSql = "D:\Java\ribao\scripts\bisp_job_daily_schema.sql"
$DumpDir   = "D:\Java\ribao\scripts\backup"
$TestHost  = "10.218.34.25"
$TestPort  = "33000"
$TestUser  = "bisp_ipu"
$TestDb    = "bisp_job_daily"

function Invoke-MySql {
    param([string]$Sql, [string]$Database = "")
    $args = @("-u", "root", "-h", "127.0.0.1", "-P", "3306", "-p$MySqlPassword")
    if ($Database) { $args += $Database }
    & $Mysql @args -e $Sql 2>&1
    if ($LASTEXITCODE -ne 0) { throw "MySQL 执行失败: $Sql" }
}

function Test-MySqlConnection {
    try {
        Invoke-MySql "SELECT 1 AS ok;"
        return $true
    } catch {
        return $false
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " bisp_job_daily 数据库恢复" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 1. 检查 MySQL 服务
$svc = Get-Service MySQL8080 -ErrorAction SilentlyContinue
if ($svc -and $svc.Status -ne "Running") {
    Write-Host "正在启动 MySQL8080 服务..." -ForegroundColor Yellow
    Start-Service MySQL8080
    Start-Sleep -Seconds 3
}

if (-not (Test-Path $Mysql)) {
    Write-Error "未找到 mysql.exe: $Mysql"
}

# 2. 测试连接
Write-Host "`n[1/5] 测试 MySQL 连接..." -ForegroundColor Green
if (-not (Test-MySqlConnection)) {
    Write-Error @"
无法连接本地 MySQL (root@127.0.0.1:3306)。
请确认:
  1. 密码是否正确（IDEA 数据源里配置的 root 密码）
  2. MySQL8080 服务是否在运行
"@
}

$dbs = & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword -N -e "SHOW DATABASES LIKE 'bisp_job_daily';" 2>$null
if ($dbs -match "bisp_job_daily") {
    Write-Host "  库 bisp_job_daily 已存在" -ForegroundColor Yellow
} else {
    Write-Host "  确认: 库 bisp_job_daily 不存在（与报错一致）" -ForegroundColor Yellow
}

# 3. 生成并导入表结构
if (-not $SkipSchema) {
    Write-Host "`n[2/5] 生成表结构 DDL..." -ForegroundColor Green
    & "$PSScriptRoot\generate_schema_from_idea.ps1"

    Write-Host "`n[3/5] 创建数据库并导入表结构..." -ForegroundColor Green
    & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword < $SchemaSql 2>&1
    if ($LASTEXITCODE -ne 0) { throw "导入表结构失败，请检查 $SchemaSql" }

    $tableCount = & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword -N -e `
        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bisp_job_daily';" 2>$null
    Write-Host "  已创建 $tableCount 张表" -ForegroundColor Green
} else {
    Write-Host "`n[2/5] 跳过建表（-SkipSchema）" -ForegroundColor Yellow
    Write-Host "`n[3/5] 跳过建表" -ForegroundColor Yellow
}

# 4. 恢复数据
Write-Host "`n[4/5] 尝试恢复数据..." -ForegroundColor Green
New-Item -ItemType Directory -Force -Path $DumpDir | Out-Null
$dataRestored = $false

# 4a. 用户指定 SQL 文件
if ($DataFile -and (Test-Path $DataFile) -and (Get-Item $DataFile).Length -gt 0) {
    Write-Host "  从指定文件导入: $DataFile" -ForegroundColor Cyan
    & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword bisp_job_daily < $DataFile
    if ($LASTEXITCODE -eq 0) { $dataRestored = $true }
}

# 4b. 从测试环境拉取
if (-not $dataRestored -and $FromTestServer) {
    Write-Host "  检测测试环境 $TestHost`:$TestPort ..." -ForegroundColor Cyan
    $tcp = Test-NetConnection -ComputerName $TestHost -Port $TestPort -WarningAction SilentlyContinue
    if ($tcp.TcpTestSucceeded) {
        $dumpFile = Join-Path $DumpDir "bisp_job_daily_from_test_$(Get-Date -Format 'yyyyMMdd_HHmmss').sql"
        Write-Host "  正在从测试环境导出到 $dumpFile ..." -ForegroundColor Cyan
        Write-Host "  提示: 测试环境密码为 Druid 加密值，需解密或使用 IDEA 中 test 数据源密码" -ForegroundColor Yellow
        # 测试环境密码需用户手动输入
        $testPwd = Read-Host "请输入测试库 bisp_ipu 的明文密码（直接回车跳过）"
        if ($testPwd) {
            & $Mysqldump -h $TestHost -P $TestPort -u $TestUser -p$testPwd `
                --single-transaction --routines --triggers --set-gtid-purged=OFF `
                $TestDb > $dumpFile 2>&1
            if ($LASTEXITCODE -eq 0 -and (Get-Item $dumpFile).Length -gt 1000) {
                & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword bisp_job_daily < $dumpFile
                if ($LASTEXITCODE -eq 0) { $dataRestored = $true }
            }
        }
    } else {
        Write-Host "  无法连接测试环境（需连接公司内网/VPN）" -ForegroundColor Red
    }
}

# 4c. 扫描本地非空备份
if (-not $dataRestored) {
    $candidates = @(
        "D:\mysbackup\all_databases_backup.sql",
        "D:\mysql_backup\bisp_job_daily_*.sql"
    )
    foreach ($pattern in $candidates) {
        $files = Get-ChildItem $pattern -ErrorAction SilentlyContinue | Where-Object { $_.Length -gt 10000 }
        foreach ($f in $files) {
            $head = Get-Content $f.FullName -TotalCount 50 -ErrorAction SilentlyContinue | Out-String
            if ($head -match "bisp_job_daily|daily_work_report") {
                Write-Host "  发现可用备份: $($f.FullName)" -ForegroundColor Cyan
                if ($f.Name -eq "all_databases_backup.sql") {
                    & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword < $f.FullName
                } else {
                    & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword bisp_job_daily < $f.FullName
                }
                if ($LASTEXITCODE -eq 0) { $dataRestored = $true; break }
            }
        }
        if ($dataRestored) { break }
    }
}

# 5. 验证结果
Write-Host "`n[5/5] 验证恢复结果..." -ForegroundColor Green
$tables = @(
    "daily_work_report", "daily_work_detail", "employee_info", "classify_tree"
)
foreach ($t in $tables) {
    $cnt = & $Mysql -u root -h 127.0.0.1 -P 3306 -p$MySqlPassword -N -e `
        "SELECT COUNT(*) FROM bisp_job_daily.$t;" 2>$null
    if ($null -ne $cnt) {
        Write-Host "  $t : $cnt 行"
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
if ($dataRestored) {
    Write-Host " 恢复完成：表结构 + 数据均已导入" -ForegroundColor Green
} else {
    Write-Host " 表结构已恢复，但数据未能自动找回" -ForegroundColor Yellow
    Write-Host @"

数据恢复建议（按优先级）:
  1. 连接公司 VPN 后重新运行:
     .\restore_bisp_job_daily.ps1 -MySqlPassword "密码" -FromTestServer -SkipSchema

  2. 在 IDEA 中连接测试库 10.218.34.25:33000/bisp_job_daily，
     右键 bisp_job_daily -> Dump Data -> 导出 SQL，再执行:
     .\restore_bisp_job_daily.ps1 -MySqlPassword "密码" -SkipSchema -DataFile "导出的.sql"

  3. 尝试恢复旧 MySQL 数据目录（2026-05-27 重装前）:
     右键 C:\ProgramData\MySQL\MySQL Server 8.0\Data -> 属性 -> 以前的版本
     若存在还原点，恢复后重启 MySQL8080 服务

  4. D:\mysql_backup\ 下的文件均为 0 字节（重装后导出的空库），不可用
"@ -ForegroundColor Yellow
}
Write-Host "========================================" -ForegroundColor Cyan
