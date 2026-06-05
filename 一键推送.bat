@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

set "REPO_ROOT=%~dp0"
set "REPO_ROOT=%REPO_ROOT:~0,-1%"
cd /d "%REPO_ROOT%"

set "GITHUB_USER=Wjh001github"
set "GITHUB_REPO=ribao-Agent"
set "REMOTE_URL=https://github.com/%GITHUB_USER%/%GITHUB_REPO%.git"

echo ========================================
echo   ribao-Agent 推送到 GitHub
echo   %REMOTE_URL%
echo ========================================
echo.
echo Token 在 https://github.com/settings/tokens 生成，勾选 repo 权限
echo.

if "%GITHUB_TOKEN%"=="" (
  set /p GITHUB_TOKEN=请输入 GitHub Token（输入时不显示，直接粘贴后回车）: 
) else (
  echo 使用环境变量 GITHUB_TOKEN
)

if "%GITHUB_TOKEN%"=="" (
  echo [错误] Token 不能为空
  pause
  exit /b 1
)

REM 仅用临时 git 配置，绕过本机 ghproxy 全局规则，不写 --global
set "TMP_GIT_CONFIG=%REPO_ROOT%\.git\tmp-push-config"
(
  echo [user]
  echo 	name = %GITHUB_USER%
  echo 	email = %GITHUB_USER%@users.noreply.github.com
) > "%TMP_GIT_CONFIG%"
set "GIT_CONFIG_GLOBAL=%TMP_GIT_CONFIG%"
set "GIT_CONFIG_SYSTEM="
set "GIT_TERMINAL_PROMPT=0"

echo.
echo [1/2] 推送到 github / main ...
git -c safe.directory="%REPO_ROOT%" -c http.proxy= -c https.proxy= -c credential.helper= push "https://%GITHUB_USER%:%GITHUB_TOKEN%@github.com/%GITHUB_USER%/%GITHUB_REPO%.git" main

if errorlevel 1 (
  echo.
  echo [失败] 请检查 Token 权限、网络，或仓库是否已创建
  pause
  exit /b 1
)

echo.
echo [2/2] 验证远程分支...
git -c safe.directory="%REPO_ROOT%" -c http.proxy= -c https.proxy= -c credential.helper= ls-remote --heads "https://%GITHUB_USER%:%GITHUB_TOKEN%@github.com/%GITHUB_USER%/%GITHUB_REPO%.git" main

echo.
echo ========================================
echo   推送成功
echo   https://github.com/%GITHUB_USER%/%GITHUB_REPO%
echo ========================================
echo.
set GITHUB_TOKEN=
pause
