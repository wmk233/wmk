@echo off
echo ========================================
echo        图片水印程序 - 快速演示
echo ========================================
echo.

echo 正在运行演示...
echo 使用默认设置为 test_images 目录中的图片添加水印
echo 设置：默认字体大小、白色字体、右下角位置
echo.

echo 启动程序中...
echo.

Get-Content test_input.txt | java ImageWatermarkApp

echo.
echo ========================================
echo              演示完成
echo ========================================
echo.
echo 请检查 test_images\test_images_watermark 目录
echo 查看生成的带水印图片
echo.
echo 生成的文件：
dir test_images\test_images_watermark /b
echo.
pause