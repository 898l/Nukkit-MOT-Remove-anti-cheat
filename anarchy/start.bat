@echo off
rem Nukkit-MOT anarchy server start script (auto-restart on crash)
cd /d %~dp0
:loop
java -Xms2G -Xmx4G -jar Nukkit-MOT-SNAPSHOT.jar
echo Server stopped. Restarting in 5 seconds... (Ctrl+C to cancel)
timeout /t 5
goto loop
