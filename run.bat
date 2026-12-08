@echo off
chcp 65001 >nul
title FurniHome - Spring Boot Server Runner (Fast Mode)
cd /d "%~dp0"

echo ======================================================================
echo    KHOI DONG NHANH HE THONG FURNIHOME - NOI THAT VA THIET BI GIA DUNG
echo ======================================================================

if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    )
)
set "PATH=%JAVA_HOME%\bin;C:\Program Files\NetBeans-17\netbeans\java\maven\bin;%PATH%"

echo [1/2] Kiem tra cong 8080 va MySQL (3306)...
powershell -NoProfile -Command "$p = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue; if ($p) { $p | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue } }; function Test-Port($port){ try { $t = New-Object System.Net.Sockets.TcpClient; $ar = $t.BeginConnect('127.0.0.1',$port,$null,$null); $ok = $ar.AsyncWaitHandle.WaitOne(300,$false); if($ok -and $t.Connected){ $t.EndConnect($ar); $t.Close(); return $true }; $t.Close(); return $false } catch { return $false } }; if (-not (Test-Port 3306) -and (Test-Path 'C:\xampp\mysql\bin\mysqld.exe')) { Write-Host '  -> Dang tu dong khoi dong MySQL XAMPP...' -ForegroundColor Cyan; Start-Process -FilePath 'C:\xampp\mysql\bin\mysqld.exe' -ArgumentList '--defaults-file=C:\xampp\mysql\bin\my.ini','--standalone' -WindowStyle Hidden; Start-Sleep -Seconds 2 }; if (Test-Port 3306) { Write-Host '  -> [OK] MySQL (127.0.0.1:3306) san sang.' -ForegroundColor Green } else { Write-Host '  -> [CANH BAO] MySQL chua bat! Hay nhan Start MySQL tren XAMPP.' -ForegroundColor Yellow }"

echo [2/2] Dang khoi dong FurniHome Spring Boot (Che do tang toc)...
echo   -> Website se tu dong mo ngay khi san sang tai: http://localhost:8080
echo   -> Nhan Ctrl + C de dung may chu.
echo ======================================================================

start "" powershell -NoProfile -Command "for($i=0;$i -lt 40;$i++){ try { $t=New-Object System.Net.Sockets.TcpClient; $ar=$t.BeginConnect('127.0.0.1',8080,$null,$null); if($ar.AsyncWaitHandle.WaitOne(250,$false) -and $t.Connected){ $t.Close(); Start-Process 'http://localhost:8080'; break }; $t.Close() } catch {}; Start-Sleep -Milliseconds 500 }"

set "MVN_CMD=mvn"
if exist "C:\Program Files\NetBeans-17\netbeans\java\maven\bin\mvn.cmd" (
    set "MVN_CMD=C:\Program Files\NetBeans-17\netbeans\java\maven\bin\mvn.cmd"
)

call "%MVN_CMD%" -o -q spring-boot:run -Dmaven.test.skip=true "-Dspring-boot.run.jvmArguments=-XX:TieredStopAtLevel=1 -Xms128m -Xmx512m"
if %ERRORLEVEL% neq 0 (
    echo   -> Thu lai che do online Maven...
    call "%MVN_CMD%" spring-boot:run -Dmaven.test.skip=true "-Dspring-boot.run.jvmArguments=-XX:TieredStopAtLevel=1 -Xms128m -Xmx512m"
)

if %ERRORLEVEL% neq 0 (
    echo.
    echo [LOI] Khong the khoi dong ung dung. Ma loi: %ERRORLEVEL%
)

pause
