#!/usr/bin/env bash
# ORMAWASMART - setup backend Laravel (Linux/macOS). Jalankan dari folder "backend".
# Prasyarat: PHP 8.2+, Composer, MySQL dengan database kosong "ormawasmart".
set -e
TARGET=../ormawasmart-api
[ -e "$TARGET" ] && { echo "Folder $TARGET sudah ada."; exit 1; }

composer create-project laravel/laravel "$TARGET"
cp -r app database routes "$TARGET"/
cd "$TARGET"
php artisan install:api --no-interaction || true
cp ../backend/routes/api.php routes/api.php

sed -i 's/^DB_CONNECTION=.*/DB_CONNECTION=mysql/; s/^# DB_HOST=.*/DB_HOST=127.0.0.1/; s/^# DB_PORT=.*/DB_PORT=3306/; s/^#\? \?DB_DATABASE=.*/DB_DATABASE=ormawasmart/; s/^# DB_USERNAME=.*/DB_USERNAME=root/; s/^# DB_PASSWORD=.*/DB_PASSWORD=/' .env

php artisan migrate:fresh --seed --force
php artisan storage:link
echo "Selesai. Jalankan: cd $TARGET && php artisan serve --host=0.0.0.0 --port=8000"
