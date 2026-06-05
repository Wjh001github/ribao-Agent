# 日报项目架构精简：删除无用文件/目录
$ErrorActionPreference = "Stop"
$Root = "D:\Java\ribao"

$dirsToRemove = @(
    "$Root\bisp-ui"
)

$filesToRemove = @(
    # 前端模板演示
    "$Root\日报前端\src\views\visualizing\demo1.vue",
    "$Root\日报前端\src\views\visualizing\demo2.vue",
    "$Root\日报前端\src\views\visualizing\mock\demo1.ts",
    "$Root\日报前端\src\views\visualizing\mock\demo2.ts",
    "$Root\日报前端\src\views\home\oss-dd114ea6-d1ef-4660-85af-326565b913d3.json",
    # 后端 Demo / 测试 / 杂项
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\controller\DemoController.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\service\IDemoService.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\service\impl\DemoServiceImpl.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\entity\BispDemoCustomer.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\dao\master\BispDemoCustomerDao.java",
    "$Root\bisp-sv\src\main\resources\mapper\master\BispDemoCustomerDao.xml",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\service\IHgjssoService.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\service\impl\HgjssoServiceImpl.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\dao\slave\TestDao.java",
    "$Root\bisp-sv\src\main\java\com\bisp\cmcc\entity\TestEntity.java",
    "$Root\bisp-sv\src\main\resources\mapper\slave\saveTest.xml",
    "$Root\bisp-sv\src\main\java\com\bisp\asiainfo\controller\情感分析模型脚本.html",
    "$Root\bisp-sv\src\main\java\com\bisp\asiainfo\controller\ribao.js",
    # 简历相关（非日报业务）
    "$Root\scripts\resume-update-batch.json",
    "$Root\scripts\resume-format-batch.json",
    "$Root\scripts\resume-format-batch2.json",
    "$Root\scripts\resume-lines.json",
    "$Root\scripts\resume-body-current.json",
    "$Root\scripts\resume-body.json",
    "$Root\scripts\update-resume.ps1",
    "$Root\scripts\optimize-resume-format.ps1",
    # 一次性分析脚本输出
    "$Root\scripts\check-chart.mjs",
    "$Root\scripts\test-resolve.mjs",
    "$Root\scripts\delete-unused-files.mjs",
    "$Root\scripts\unused-output.txt",
    "$Root\scripts\unused-output-fresh.txt",
    "$Root\scripts\deleted-files-manifest.json"
)

foreach ($d in $dirsToRemove) {
    if (Test-Path $d) {
        Write-Host "Remove-Dir: $d"
        Remove-Item -LiteralPath $d -Recurse -Force
    }
}

$removed = @()
foreach ($f in $filesToRemove) {
    if (Test-Path -LiteralPath $f) {
        Remove-Item -LiteralPath $f -Force
        $removed += $f
        Write-Host "Removed: $f"
    }
}

# 清理空目录
function Remove-EmptyDirs($dir) {
    if (-not (Test-Path $dir)) { return }
    Get-ChildItem -LiteralPath $dir -Directory -Recurse | Sort-Object FullName -Descending | ForEach-Object {
        if (-not (Get-ChildItem -LiteralPath $_.FullName -Force | Select-Object -First 1)) {
            Remove-Item -LiteralPath $_.FullName -Force -ErrorAction SilentlyContinue
        }
    }
}
Remove-EmptyDirs "$Root\日报前端\src\views"
Remove-EmptyDirs "$Root\bisp-sv\src\main\java\com\bisp\cmcc"

Write-Host "`nDone. Files removed: $($removed.Count)"
