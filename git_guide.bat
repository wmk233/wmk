@echo off
echo ========================================
echo           Git 操作指南
echo ========================================
echo.

echo 当前Git状态：
git status
echo.

echo 最近的提交历史：
git log --oneline -5
echo.

echo 常用Git命令：
echo git status          - 查看仓库状态
echo git add .           - 添加所有修改的文件
echo git commit -m "信息" - 提交修改
echo git log             - 查看提交历史
echo git diff            - 查看修改内容
echo.

echo 如果你想要推送到远程仓库：
echo 1. 在GitHub/GitLab创建仓库
echo 2. git remote add origin [仓库URL]
echo 3. git push -u origin master
echo.
pause