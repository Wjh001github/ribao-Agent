# 一键初始化 bisp_job_daily（表结构 + 模拟数据）
# 用法: .\init_local_db.ps1

$Mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$SqlFile = "$PSScriptRoot\bisp_job_daily_init.sql"
$Password = "123456"

$svc = Get-Service MySQL8080 -ErrorAction SilentlyContinue
if ($svc -and $svc.Status -ne "Running") {
    Start-Service MySQL8080
    Start-Sleep -Seconds 2
}

& $Mysql -u root "-p$Password" -h 127.0.0.1 -P 3306 --default-character-set=utf8mb4 -e "source D:/Java/ribao/scripts/bisp_job_daily_init.sql"

Write-Host "初始化完成。测试账号: liming / 123456" -ForegroundColor Green
