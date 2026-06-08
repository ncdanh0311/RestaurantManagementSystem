@echo off
cd /d "%~dp0RestaurantApp"
set "PATH=%CD%\native\sqlserver-auth;%PATH%"
set "DEBUG="
call mvnw.cmd spring-boot:run
