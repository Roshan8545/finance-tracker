@REM ----------------------------------------------------------------------------
@REM Maven Wrapper script for Windows (Robust with PATH fallback)
@REM ----------------------------------------------------------------------------

@IF "%DEBUG%" == "" @ECHO OFF
@SETLOCAL ENABLEDELAYEDEXPANSION ENABLEEXTENSIONS

SET ERROR_CODE=0

@REM Determine Java executable
SET "JAVACMD=java"
IF NOT "%JAVA_HOME%" == "" (
    IF EXIST "%JAVA_HOME%\bin\java.exe" (
        SET "JAVACMD=%JAVA_HOME%\bin\java.exe"
    )
)

SET MAVEN_PROJECTBASEDIR=%~dp0
IF NOT "%MAVEN_PROJECTBASEDIR%"=="" SET MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%

SET WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

"%JAVACMD%" %JVM_CONFIG_MAVEN_PROPS% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" -cp %WRAPPER_JAR% %WRAPPER_LAUNCHER% %*
IF ERRORLEVEL 1 GOTO error
GOTO end

:error
SET ERROR_CODE=%ERRORLEVEL%

:end
@ENDLOCAL
EXIT /B %ERROR_CODE%
