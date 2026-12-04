@echo off
setlocal EnableExtensions EnableDelayedExpansion
chcp 65001 >nul

if not exist "docs" mkdir "docs"
set "TEP_KET_QUA=docs\ket-qua-kiem-thu.txt"

call :thuc_hien > "%TEP_KET_QUA%" 2>&1
set "MA_THOAT=%ERRORLEVEL%"

type "%TEP_KET_QUA%"
exit /b %MA_THOAT%

:thuc_hien
echo ============================================================
echo KIEM THU TU DONG - DE 10: DON HANG CUA HANG TRUC TUYEN
echo ============================================================
echo.

echo [Buoc 1] Xoa thu muc bin/ cu va bien dich lai src/, test/ (Java 21)...
if exist "bin" rmdir /s /q "bin"
if exist "bin" (
    echo Khong the xoa thu muc bin/ cu.
    echo HỎNG
    exit /b 1
)
mkdir "bin"

(for /f "delims=" %%f in ('dir /s /b "src\*.java" "test\*.java" 2^>nul') do (
    set "DUONG_DAN=%%f"
    echo "!DUONG_DAN:\=/!"
)) > "bin\sources.txt"
javac --release 21 -encoding UTF-8 -cp "lib\*;src;test" -d "bin" @"bin\sources.txt"
if errorlevel 1 (
    del /q "bin\sources.txt" >nul 2>&1
    echo Bien dich that bai.
    echo HỎNG
    exit /b 1
)
del /q "bin\sources.txt" >nul 2>&1
echo Bien dich thanh cong (Java 21).
echo.

echo [Buoc 2 va 3] Chay toan bo kiem thu JUnit 5 (lap 5 lan cho de da luong)...
set "JUNIT_CP=bin;test"
for %%j in (lib\*.jar) do set "JUNIT_CP=!JUNIT_CP!;%%j"
set "CO_LOI=0"

for /L %%i in (1,1,5) do (
    echo ------------------------------------------------------------
    echo LAN CHAY %%i / 5
    echo ------------------------------------------------------------
    java -jar "lib\junit-platform-console-standalone-1.14.5.jar" execute --disable-ansi-colors -cp "!JUNIT_CP!" --scan-class-path
    if !errorlevel! neq 0 (
        set "CO_LOI=1"
        echo [Ket qua lan %%i/5]: HONG
    ) else (
        echo [Ket qua lan %%i/5]: DAT
    )
    echo.
)

echo ============================================================
if "!CO_LOI!"=="0" (
    echo ĐẠT
    exit /b 0
) else (
    echo HỎNG
    exit /b 1
)
