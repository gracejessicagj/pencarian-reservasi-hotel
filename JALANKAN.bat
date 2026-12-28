@echo off
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo JDK 17 atau lebih baru belum terpasang.
  pause
  exit /b 1
)
if exist build rmdir /s /q build
mkdir build
javac --release 17 -encoding UTF-8 -d build -sourcepath src\main\java src\main\java\hotel\AplikasiUtama.java src\main\java\hotel\pengujian\UjiKebenaran.java
if errorlevel 1 (
  echo Kompilasi gagal.
  pause
  exit /b 1
)
if "%~1"=="" (
  start "" javaw -cp build hotel.AplikasiUtama
) else if "%~1"=="tes" (
  java -Dstdout.encoding=UTF-8 -cp build hotel.pengujian.UjiKebenaran data\hotel_bookings.csv
) else (
  java -Dstdout.encoding=UTF-8 -cp build hotel.AplikasiUtama %*
)
