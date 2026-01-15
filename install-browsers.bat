@echo off
echo Installing Playwright browsers...
call mvn compile exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium"
pause
