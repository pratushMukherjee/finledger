@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM Maven Wrapper script for Windows
@REM Downloads Maven if not present, then runs it

@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"
set "MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"

set "MAVEN_DIST_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"

set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6"

if exist "%MAVEN_HOME%\bin\mvn.cmd" goto runMaven

echo Downloading Maven from %MAVEN_DIST_URL%...
set "MAVEN_TMPDIR=%TEMP%\maven-wrapper-%RANDOM%"
mkdir "%MAVEN_TMPDIR%"
set "MAVEN_ZIP=%MAVEN_TMPDIR%\maven.zip"

where powershell >nul 2>nul
if %ERRORLEVEL% equ 0 (
    powershell -Command "Invoke-WebRequest -Uri '%MAVEN_DIST_URL%' -OutFile '%MAVEN_ZIP%'"
) else (
    echo Error: PowerShell not found. Please install Maven manually.
    exit /b 1
)

echo Extracting Maven...
powershell -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_TMPDIR%' -Force"

if not exist "%MAVEN_HOME%\.." mkdir "%MAVEN_HOME%\.."
move "%MAVEN_TMPDIR%\apache-maven-3.9.6" "%MAVEN_HOME%"
rmdir /s /q "%MAVEN_TMPDIR%"
echo Maven installed to %MAVEN_HOME%

:runMaven
set "MVN_CMD=%MAVEN_HOME%\bin\mvn.cmd"

if defined JAVA_HOME (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_CMD=java"
)

"%MVN_CMD%" %*

endlocal
