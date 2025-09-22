@echo off
echo ========================================
echo        图片水印程序 - 自定义测试
echo ========================================
echo.

set /p image_path="请输入你的图片文件夹路径: "
echo.

if not exist "%image_path%" (
    echo 错误：指定的路径不存在！
    echo 请检查路径是否正确。
    pause
    exit /b 1
)

echo 找到图片目录：%image_path%
echo.

echo 请选择预设配置或手动配置：
echo 1. 使用预设配置（默认字体大小，白色，右下角）
echo 2. 手动配置所有选项
set /p config_choice="请选择 (1-2): "

if "%config_choice%"=="1" (
    echo 使用预设配置处理图片...
    echo.
    (
    echo %image_path%
    echo.
    echo.
    echo.
    ) | java ImageWatermarkApp
) else (
    echo 启动手动配置模式...
    echo.
    (
    echo %image_path%
    ) | java ImageWatermarkApp
)

echo.
echo ========================================
echo              处理完成
echo ========================================
echo.
echo 请检查原目录下的 *_watermark 子目录
echo 查看生成的带水印图片
echo.
pause