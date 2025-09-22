@echo off
echo ========================================
echo           路径验证工具
echo ========================================
echo.

set /p test_path="请输入要验证的路径: "

echo.
echo 正在验证路径：%test_path%

if exist "%test_path%" (
    if exist "%test_path%\*" (
        echo ✓ 路径存在且是目录
        echo.
        echo 目录中的文件：
        dir "%test_path%" /b
        echo.
        echo 图片文件（JPG、PNG、BMP、GIF）：
        dir "%test_path%\*.jpg" "%test_path%\*.jpeg" "%test_path%\*.png" "%test_path%\*.bmp" "%test_path%\*.gif" /b 2>nul
        if %ERRORLEVEL% NEQ 0 (
            echo 未找到支持的图片文件
        )
    ) else (
        echo ✗ 路径存在但不是目录（可能是文件）
        echo 请输入文件夹路径，而不是文件路径
    )
) else (
    echo ✗ 路径不存在
    echo 请检查路径是否正确
)

echo.
pause