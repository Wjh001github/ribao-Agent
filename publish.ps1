# ribao-Agent 推送到 GitHub（Wjh001github）
# PowerShell 内粘贴 Token，绕过 ghproxy 与凭据弹窗
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
chcp 65001 | Out-Null

$RepoRoot = $PSScriptRoot
$GitHubUser = "Wjh001github"
$RepoName = "ribao-Agent"
$TmpConfig = Join-Path $RepoRoot ".git\tmp-push-config"

@"
[user]
	name = $GitHubUser
	email = $GitHubUser@users.noreply.github.com
"@ | Set-Content -Path $TmpConfig -Encoding UTF8

$env:GIT_CONFIG_GLOBAL = $TmpConfig
$env:GIT_CONFIG_SYSTEM = ""
$env:GIT_TERMINAL_PROMPT = "0"

Write-Host ""
Write-Host "=========================================="
Write-Host " ribao-Agent 推送到 GitHub"
Write-Host "=========================================="
Write-Host ""
Write-Host "目标: https://github.com/$GitHubUser/$RepoName"
Write-Host ""
Write-Host "Token: https://github.com/settings/tokens （勾选 repo）"
Write-Host ""

if ($env:GITHUB_TOKEN) {
    $token = $env:GITHUB_TOKEN
    Write-Host "使用环境变量 GITHUB_TOKEN"
} else {
    $secure = Read-Host "Token" -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    $token = [Runtime.InteropServices.Marshal]::PtrToStringAuto($ptr)
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
}

if (-not $token -or $token.Length -lt 10) {
    throw "Token 为空，请重新运行"
}

Set-Location $RepoRoot
$pushUrl = "https://${GitHubUser}:$token@github.com/${GitHubUser}/${RepoName}.git"

Write-Host ""
Write-Host ">>> 正在推送 main ..."

git -c safe.directory=$RepoRoot -c http.proxy= -c https.proxy= -c credential.helper= push $pushUrl main

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "推送失败。请检查 Token（repo 权限）与网络。"
    throw "git push 失败"
}

Write-Host ""
Write-Host ">>> 验证远程 main ..."
git -c safe.directory=$RepoRoot -c http.proxy= -c https.proxy= -c credential.helper= ls-remote --heads $pushUrl main

Write-Host ""
Write-Host "=========================================="
Write-Host " 推送成功"
Write-Host " https://github.com/$GitHubUser/$RepoName"
Write-Host "=========================================="
Write-Host ""

$token = $null
