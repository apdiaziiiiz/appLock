@rem
@rem  Gradle start up script for Windows
@rem
@if "%DEBUG%"=="" @echo off
@if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

if defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot

:findJavaFromJavaHome
set JAVA_EXE=%JAVA_HOME%\bin\java.exe

if exist "%JAVA_EXE%" goto execute

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
echo Please set the JAVA_HOME variable in your environment to match the location of your Java installation.
goto fail

:execute
set DEFAULT_JVM_OPTS="-Xmx2048m"

if exist "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" (
    "%JAVA_EXE%" %DEFAULT_JVM_OPTS% -jar "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" %*
) else (
    echo Gradle wrapper jar not initialized yet. Sync in Android Studio to initialize wrapper jar.
)

:end
@if "%OS%"=="Windows_NT" endlocal
:fail
