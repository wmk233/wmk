@echo off
echo =======================================================
echo           图片水印程序 - 编译和运行
echo =======================================================

echo.
echo 正在编译 Java 程序...
javac -cp . ImageWatermarkApp.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo 编译失败！请检查 Java 环境是否正确安装。
    echo 确保已安装 JDK 并配置了 PATH 环境变量。
    pause
    exit /b 1
)

echo 编译成功！
echo.
echo 正在启动程序...
echo.

java -cp . ImageWatermarkApp

echo.
echo 程序运行结束。
pause