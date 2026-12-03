$ErrorActionPreference = 'Stop'

$jdkHome = Get-ChildItem (Join-Path $PSScriptRoot '.toolchain\jdk21') -Directory |
    Select-Object -First 1 -ExpandProperty FullName
$mavenHome = Get-ChildItem (Join-Path $PSScriptRoot '.toolchain\maven') -Directory |
    Select-Object -First 1 -ExpandProperty FullName

if (-not $jdkHome -or -not $mavenHome) {
    throw 'JDK ou Maven não encontrado em .toolchain. Reinstale as ferramentas antes de iniciar o preview.'
}

$env:JAVA_HOME = $jdkHome
$env:MAVEN_HOME = $mavenHome
$env:Path = "$jdkHome\bin;$mavenHome\bin;$env:Path"
$localRepository = Join-Path $PSScriptRoot '.toolchain\m2'

Push-Location (Join-Path $PSScriptRoot 'app')
try {
    & (Join-Path $mavenHome 'bin\mvn.cmd') "-Dmaven.repo.local=$localRepository" spring-boot:run
    $exitCode = $LASTEXITCODE
} finally {
    Pop-Location
}

exit $exitCode
