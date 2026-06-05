# 从旧项目 IDEA 缓存生成 bisp_job_daily 建表脚本
$IdeaXml = "D:\Company\gongzuoribao20240828\.idea\dataSources\d921c425-8fca-42c1-a822-03b31d5b0967.xml"
$OutSql  = "D:\Java\ribao\scripts\bisp_job_daily_schema.sql"

if (-not (Test-Path $IdeaXml)) {
    Write-Error "IDEA 缓存文件不存在: $IdeaXml"
    exit 1
}

[xml]$doc = Get-Content $IdeaXml -Encoding UTF8

$schema = $doc.GetElementsByTagName("schema") | Where-Object { $_.name -eq "bisp_job_daily" } | Select-Object -First 1
if (-not $schema) {
    Write-Error "未找到 bisp_job_daily schema"
    exit 1
}
$schemaId = $schema.id

$tables = @{}
foreach ($t in ($doc.GetElementsByTagName("table") | Where-Object { $_.parent -eq $schemaId })) {
    $tables[$t.id] = [ordered]@{
        Name      = $t.name
        Comment   = $t.Comment
        Engine    = if ($t.Engine) { $t.Engine } else { "InnoDB" }
        Collation = if ($t.CollationName) { $t.CollationName } else { "utf8mb4_unicode_ci" }
        Columns   = @()
        Keys      = @()
    }
}

foreach ($c in $doc.GetElementsByTagName("column")) {
    if (-not $tables.ContainsKey($c.parent)) { continue }
    $dt = ($c.DataType -replace '\|0s$', '')
    $tables[$c.parent].Columns += [ordered]@{
        Name    = $c.name
        Type    = $dt
        NotNull = [bool]$c.NotNull
        Auto    = [bool]$c.SequenceIdentity
        Comment = $c.Comment
        Pos     = [int]$c.Position
    }
}

foreach ($k in $doc.GetElementsByTagName("key")) {
    if (-not $tables.ContainsKey($k.parent)) { continue }
    $tables[$k.parent].Keys += [ordered]@{
        Name    = $k.name
        Cols    = $k.ColNames
        Primary = [bool]$k.Primary
    }
}

$lines = @(
    "CREATE DATABASE IF NOT EXISTS bisp_job_daily DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;",
    "USE bisp_job_daily;",
    ""
)

foreach ($t in ($tables.Values | Sort-Object Name)) {
    $colLines = @()
    foreach ($c in ($t.Columns | Sort-Object Pos)) {
        $line = "  ``$($c.Name)`` $($c.Type)"
        if ($c.Auto) { $line += " NOT NULL AUTO_INCREMENT" }
        elseif ($c.NotNull) { $line += " NOT NULL" }
        if ($c.Comment) { $line += " COMMENT '$($c.Comment -replace "'", "''")'" }
        $colLines += $line
    }
    foreach ($k in $t.Keys) {
        if ($k.Primary) { $colLines += "  PRIMARY KEY (``$($k.Cols)``)" }
    }
    $tblComment = if ($t.Comment) { " COMMENT='$($t.Comment -replace "'", "''")'" } else { "" }
    $lines += "CREATE TABLE IF NOT EXISTS ``$($t.Name)`` ("
    $lines += ($colLines -join ",`n")
    $lines += ") ENGINE=$($t.Engine) DEFAULT CHARSET=utf8mb4 COLLATE=$($t.Collation)$tblComment;"
    $lines += ""
}

# 补充 IDEA 缓存中缺失的 5 张表（较新版本新增）
$lines += @(
    "CREATE TABLE IF NOT EXISTS ``lap_info`` (",
    "  ``id`` bigint NOT NULL AUTO_INCREMENT,",
    "  ``lap_name`` varchar(255) DEFAULT NULL,",
    "  ``lap_code`` varchar(125) DEFAULT NULL,",
    "  ``create_time`` datetime DEFAULT NULL,",
    "  PRIMARY KEY (``id``)",
    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;",
    "",
    "CREATE TABLE IF NOT EXISTS ``notifications`` (",
    "  ``id`` bigint NOT NULL AUTO_INCREMENT,",
    "  ``title`` varchar(255) DEFAULT NULL,",
    "  ``content`` text,",
    "  ``type`` int DEFAULT NULL,",
    "  ``create_time`` datetime DEFAULT NULL,",
    "  ``create_user`` bigint DEFAULT NULL,",
    "  PRIMARY KEY (``id``)",
    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;",
    "",
    "CREATE TABLE IF NOT EXISTS ``notification_comments`` (",
    "  ``id`` bigint NOT NULL AUTO_INCREMENT,",
    "  ``notification_id`` bigint DEFAULT NULL,",
    "  ``content`` text,",
    "  ``create_time`` datetime DEFAULT NULL,",
    "  ``create_user`` bigint DEFAULT NULL,",
    "  PRIMARY KEY (``id``)",
    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;",
    "",
    "CREATE TABLE IF NOT EXISTS ``notification_read_status`` (",
    "  ``id`` bigint NOT NULL AUTO_INCREMENT,",
    "  ``notification_id`` bigint DEFAULT NULL,",
    "  ``user_id`` bigint DEFAULT NULL,",
    "  ``read_status`` tinyint DEFAULT NULL,",
    "  ``read_time`` datetime DEFAULT NULL,",
    "  PRIMARY KEY (``id``)",
    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;",
    "",
    "CREATE TABLE IF NOT EXISTS ``work_table`` (",
    "  ``id`` bigint NOT NULL AUTO_INCREMENT,",
    "  ``name`` varchar(255) DEFAULT NULL,",
    "  ``content`` text,",
    "  ``create_time`` datetime DEFAULT NULL,",
    "  PRIMARY KEY (``id``)",
    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;",
    ""
)

New-Item -ItemType Directory -Force -Path (Split-Path $OutSql) | Out-Null
$lines -join "`n" | Set-Content $OutSql -Encoding UTF8
Write-Host "已生成 $($tables.Count + 5) 张表的 DDL -> $OutSql"
