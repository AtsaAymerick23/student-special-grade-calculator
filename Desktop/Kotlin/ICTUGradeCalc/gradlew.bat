@echo off
rem Gradle Wrapper for Windows
setlocal
set APP_HOME=%~dp0
set WRAPPER_JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar

if "%JAVA_HOME%"=="" (
  set JAVA_CMD=java
) else (
  set JAVA_CMD=%JAVA_HOME%\bin\java
)

if not exist "%WRAPPER_JAR%" (
  echo Gradle wrapper jar not found. Please run setup first.
  echo See README.md for instructions.
  exit /b 1
)

"%JAVA_CMD%" -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
endlocal
