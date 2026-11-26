@echo off
chcp 65001 >nul
title FurniHome - Spring Boot Server Runner
cd /d "%~dp0"

echo ======================================================================
echo    KHOI DONG HE THONG FURNIHOME - NOI THAT VA THIET BI GIA DUNG
echo ======================================================================

if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    )
)
set "PATH=%JAVA_HOME%\bin;C:\Program Files\NetBeans-17\netbeans\java\maven\bin;%PATH%"

echo [1/3] Kiem tra va giai phong cong 8080 neu dang bi chiem dung...
powershell -NoProfile -Command "Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }" >nul 2>&1

echo [2/3] Kiem tra co so du lieu MySQL (Cong 3306)...
powershell -NoProfile -Command "$c = Test-NetConnection -ComputerName 127.0.0.1 -Port 3306 -WarningAction SilentlyContinue -InformationLevel Quiet; if (-not $c -and (Test-Path 'C:\xampp\mysql\bin\mysqld.exe')) { Write-Host '  -> Dang tu dong khoi dong MySQL XAMPP...' -ForegroundColor Cyan; Start-Process -FilePath 'C:\xampp\mysql\bin\mysqld.exe' -ArgumentList '--defaults-file=C:\xampp\mysql\bin\my.ini --standalone' -WindowStyle Hidden; Start-Sleep -Seconds 2; $c = Test-NetConnection -ComputerName 127.0.0.1 -Port 3306 -WarningAction SilentlyContinue -InformationLevel Quiet; }; if ($c) { Write-Host '  -> [OK] MySQL dang hoat dong san sang.' -ForegroundColor Green; } else { Write-Host '  -> [CANH BAO] MySQL chua bat! Hay nhan nut Start MySQL tren XAMPP Control Panel.' -ForegroundColor Yellow; }"

echo [3/3] Dang khoi dong FurniHome Spring Boot...
echo   -> Website se tu dong mo tai: http://localhost:8080
echo   -> Nhan Ctrl + C de dung may chu.
echo ======================================================================

start "" powershell -NoProfile -Command "Start-Sleep -Seconds 7; Start-Process 'http://localhost:8080'"

if exist "C:\Program Files\NetBeans-17\netbeans\java\maven\bin\mvn.cmd" (
    call "C:\Program Files\NetBeans-17\netbeans\java\maven\bin\mvn.cmd" spring-boot:run
) else (
    call mvn spring-boot:run
)

if %ERRORLEVEL% neq 0 (
    echo.
    echo [LOI] Khong the khoi dong ung dung. Ma loi: %ERRORLEVEL%
)

pause
