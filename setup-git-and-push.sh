#!/bin/bash
# ===================================================
#  Git 仓库初始化、提交并推送到 GitHub
#  使用方法：bash setup-git-and-push.sh
# ===================================================

set -e

PROJECT_DIR="C:/Users/周沿洄/Desktop/网页主要代码"
REMOTE_URL="https://github.com/xiaolunnu/Online-Course-Manage-System.git"

echo "========================================="
echo "  在线课程管理系统 - Git 初始化与推送"
echo "========================================="
echo ""

cd "$PROJECT_DIR"

# ---- 第一步：初始化 Git 仓库 ----
echo "[1/4] 初始化 Git 仓库..."
if [ -d ".git" ]; then
    echo "  .git 目录已存在，跳过 git init"
else
    git init
    echo "  Git 仓库已初始化"
fi

# ---- 第二步：配置远程仓库 ----
echo ""
echo "[2/4] 配置远程仓库..."
if git remote get-url origin 2>/dev/null; then
    echo "  远程仓库 origin 已存在，更新 URL..."
    git remote set-url origin "$REMOTE_URL"
else
    git remote add origin "$REMOTE_URL"
    echo "  已添加远程仓库: $REMOTE_URL"
fi

# ---- 第三步：添加所有文件并提交 ----
echo ""
echo "[3/4] 添加文件并提交..."
git add -A
git status

echo ""
echo "请输入提交信息（直接回车使用默认信息）:"
read -r COMMIT_MSG

if [ -z "$COMMIT_MSG" ]; then
    COMMIT_MSG="初始化提交：在线课程管理系统（Spring Boot + Vue 3 + MyBatis）"
fi

git commit -m "$COMMIT_MSG"
echo "  提交完成"

# ---- 第四步：推送到 GitHub ----
echo ""
echo "[4/4] 推送到 GitHub..."
echo "  目标仓库: $REMOTE_URL"
echo "  分支: main"
echo ""

# 尝试推送到 main 分支
if git push -u origin main 2>/dev/null; then
    echo ""
    echo "========================================="
    echo "  ✅ 推送成功！"
    echo "     仓库地址: $REMOTE_URL"
    echo "========================================="
else
    # 如果 main 失败，尝试 master
    echo "  main 分支推送失败，尝试 master 分支..."
    git branch -M master
    if git push -u origin master 2>/dev/null; then
        echo ""
        echo "========================================="
        echo "  ✅ 推送成功（master 分支）！"
        echo "     仓库地址: $REMOTE_URL"
        echo "========================================="
    else
        echo ""
        echo "========================================="
        echo "  ❌ 推送失败！"
        echo ""
        echo "  可能的原因："
        echo "  1. GitHub 仓库不存在或没有写入权限"
        echo "  2. 需要先在 GitHub 上创建空仓库"
        echo "  3. 需要配置 GitHub 认证（token 或 SSH key）"
        echo ""
        echo "  请手动执行以下命令："
        echo "    cd \"$PROJECT_DIR\""
        echo "    git remote add origin $REMOTE_URL"
        echo "    git branch -M main"
        echo "    git push -u origin main"
        echo "========================================="
    fi
fi
