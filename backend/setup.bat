@echo off
REM ORMAWASMART - setup backend Laravel (Laragon/Windows). Jalankan dari terminal Laragon di folder "backend".
REM Prasyarat: Laragon (PHP 8.2+, MySQL, Composer) sudah berjalan. Buat database kosong "ormawasmart" di MySQL.

set TARGET=..\ormawasmart-api
if exist %TARGET% (echo Folder %TARGET% sudah ada, hapus dulu atau ganti nama. & exit /b 1)

call composer create-project laravel/laravel %TARGET% || exit /b 1
xcopy /E /Y /I app %TARGET%\app >nul
xcopy /E /Y /I database %TARGET%\database >nul
xcopy /E /Y /I routes %TARGET%\routes >nul

cd %TARGET%
call php artisan install:api --no-interaction
REM install:api membuat routes/api.php baru; kembalikan versi kita
copy /Y ..\backend\routes\api.php routes\api.php >nul

powershell -Command "(Get-Content .env) -replace 'DB_CONNECTION=.*','DB_CONNECTION=mysql' -replace '# DB_HOST=.*','DB_HOST=127.0.0.1' -replace '# DB_PORT=.*','DB_PORT=3306' -replace '# DB_DATABASE=.*','DB_DATABASE=ormawasmart' -replace 'DB_DATABASE=laravel','DB_DATABASE=ormawasmart' -replace '# DB_USERNAME=.*','DB_USERNAME=root' -replace '# DB_PASSWORD=.*','DB_PASSWORD=' | Set-Content .env"

call php artisan migrate:fresh --seed --force
call php artisan storage:link
echo.
echo Selesai. Jalankan server agar bisa diakses HP:
echo   cd %TARGET% ^&^& php artisan serve --host=0.0.0.0 --port=8000
