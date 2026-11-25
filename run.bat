@echo off
chcp 65001 >nul
title FurniHome - Spring Boot Server Runner
echo ======================================================================
echo    KHỞI ĐỘNG HỆ THỐNG FURNIHOME - NỘI THẤT VÀ THIẾT BỊ GIA DỤNG
echo ======================================================================

set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "PATH=%JAVA_HOME%\bin;C:\Program Files\NetBeans-17\netbeans\java\maven\bin;%PATH%"

echo [1/3] Kiểm tra & giải phóng cổng 8080 nếu đang bị chiếm dụng...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    echo   -> Đang tắt tiến trình cũ PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

echo [2/3] Kiểm tra MySQL XAMPP (Cổng 3306)...
netstat -ano | findstr :3306 >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo   [CẢNH BÁO] MySQL chưa bật! Hãy nhấn Start MySQL trên XAMPP Control Panel.
) else (
    echo   -> [OK] MySQL đang hoạt động sẵn sàng.
)

echo [3/3] Đang khởi động FurniHome Spring Boot...
echo   -> Truy cập website: http://localhost:8080
echo ======================================================================
cd /d "%~dp0"
call "C:\Program Files\NetBeans-17\netbeans\java\maven\bin\mvn.cmd" spring-boot:run
pause
