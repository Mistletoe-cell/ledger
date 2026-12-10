@echo off
chcp 65001 >nul
title 推送记账 App 到 GitHub

echo ============================================
echo   随手记账 App - 推送到 GitHub
echo ============================================
echo.
echo 使用方法：
echo   1. 先去 https://github.com/new 新建一个空仓库
echo      - Repository name 填：ledger
echo      - 不要勾选 README / .gitignore / License
echo      - 点 Create repository
echo.
echo   2. 把下面命令里的“你的用户名”换成你自己的 GitHub 用户名
echo      然后在 Git Bash 里逐行执行（不要在本窗口执行）
echo.
echo --------------------------------------------
echo   cd "C:/Users/gat/WorkBuddy/2026-12-10-17-03-53/Ledger"
echo   git remote add origin https://github.com/你的用户名/ledger.git
echo   git push -u origin main
echo --------------------------------------------
echo.
echo 执行 git push 时会弹出 GitHub 登录窗口：
echo   - 选 "Sign in with your browser"
echo   - 在浏览器里登录并授权
echo   - 回到终端，推送自动完成
echo.
echo 如果提示 remote already exists，先执行：
echo   git remote remove origin
echo 再重新 add。
echo.
pause
