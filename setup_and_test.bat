@echo off
echo =======================================================
echo           图片水印程序 - 完整测试套件
echo =======================================================

echo.
echo 1. 编译程序...
javac ImageWatermarkApp.java
javac CreateTestImage.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo 编译失败！请检查 Java 环境。
    pause
    exit /b 1
)

echo    ✓ 编译成功！
echo.

echo 2. 创建测试图片...
java CreateTestImage

if %ERRORLEVEL% NEQ 0 (
    echo    ⚠ 创建测试图片失败，但不影响主程序运行
) else (
    echo    ✓ 测试图片创建成功！
)

echo.
echo 3. 启动水印程序...
echo    提示：你可以使用刚创建的 test_images 目录来测试程序
echo    测试目录的完整路径是：%CD%\test_images
echo.

java ImageWatermarkApp

echo.
echo =======================================================
echo                    程序运行完成
echo =======================================================
pause