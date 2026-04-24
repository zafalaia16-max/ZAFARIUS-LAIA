@echo off
setlocal

set "APP_DIR=%~dp0"
cd /d "%APP_DIR%"

if defined JAVA_HOME (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
    if exist "C:\Program Files\Apache NetBeans\jdk\bin\java.exe" (
        set "JAVA_HOME=C:\Program Files\Apache NetBeans\jdk"
        set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    ) else (
        set "JAVA_EXE=java"
    )
)

if exist "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" (
    set "MVN_CMD=C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
) else (
    set "MVN_CMD=mvn"
)

echo [1/3] Compile project...
call "%MVN_CMD%" -q -DskipTests compile
if errorlevel 1 (
    echo Gagal compile project.
    exit /b 1
)

echo [2/3] Build runtime classpath...
call "%MVN_CMD%" -q dependency:build-classpath "-Dmdep.outputFile=cp.txt"
if errorlevel 1 (
    echo Gagal membuat classpath runtime.
    exit /b 1
)

set /p DEP_CP=<cp.txt
set "FULL_CP=target\classes;%DEP_CP%"

echo [3/3] Menjalankan aplikasi...
"%JAVA_EXE%" --enable-native-access=ALL-UNNAMED -cp "%FULL_CP%" com.perpustakaan.Main

endlocal
