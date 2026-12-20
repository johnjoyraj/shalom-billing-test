@rem Gradle startup script for Windows
@echo off
set APP_HOME=%~dp0
java.exe -Xmx64m -Xms64m -classpath "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
