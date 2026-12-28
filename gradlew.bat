@echo off
setlocal
set "APP_HOME=%~dp0"
set "JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar"
set "EXPECTED=ed2c26eba7cfb93cc2b7785d05e534f07b5b48b5e7fc941921cd098628abca58"
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $j=$env:JAR; $h=$env:EXPECTED; if (-not (Test-Path -LiteralPath $j)) { $t=$j+'.tmp'; try { Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.1.1/gradle/wrapper/gradle-wrapper.jar' -OutFile $t; if ((Get-FileHash -LiteralPath $t -Algorithm SHA256).Hash -ne $h) { throw 'Wrapper checksum mismatch' }; Move-Item -LiteralPath $t -Destination $j -Force } finally { if (Test-Path -LiteralPath $t) { Remove-Item -LiteralPath $t } } }; if ((Get-FileHash -LiteralPath $j -Algorithm SHA256).Hash -ne $h) { throw 'Wrapper checksum mismatch' }"
if errorlevel 1 exit /b 1
if "%~1"=="--setup-only" (
 echo Gradle wrapper ready.
 exit /b 0
)
set "JAVA=java.exe"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -classpath "%JAR%" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
