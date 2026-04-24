$ErrorActionPreference = "Stop"

$appDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $appDir

if (-not $env:JAVA_HOME -and (Test-Path "C:\Program Files\Apache NetBeans\jdk\bin\java.exe")) {
    $env:JAVA_HOME = "C:\Program Files\Apache NetBeans\jdk"
}

$javaExe = if ($env:JAVA_HOME) {
    Join-Path $env:JAVA_HOME "bin\java.exe"
} else {
    "java"
}

$mvnCmd = if (Test-Path "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd") {
    "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
} else {
    "mvn"
}

Write-Host "[1/3] Compile project..."
& $mvnCmd -q -DskipTests compile

Write-Host "[2/3] Build runtime classpath..."
& $mvnCmd -q dependency:build-classpath "-Dmdep.outputFile=cp.txt"

$depCp = Get-Content "cp.txt" -Raw
$fullCp = "target/classes;$depCp"

Write-Host "[3/3] Menjalankan aplikasi..."
& $javaExe --enable-native-access=ALL-UNNAMED -cp $fullCp com.perpustakaan.Main
