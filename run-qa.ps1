param(
    [switch]$Headed
)

$ErrorActionPreference = 'Stop'
$qaProject = Join-Path $PSScriptRoot 'qa-playwright'
$npm = Get-Command 'npm.cmd' -ErrorAction SilentlyContinue

if (-not $npm) {
    throw 'Node.js e npm precisam estar disponíveis no PATH.'
}

$testArguments = @('test', '--', '--project=chromium')
if ($Headed) { $testArguments += '--headed' }
$env:PLAYWRIGHT_BROWSERS_PATH = Join-Path $PSScriptRoot '.toolchain\playwright-browsers'

Push-Location $qaProject
try {
    & $npm.Source run install:browser
    $exitCode = $LASTEXITCODE
    if ($exitCode -eq 0) {
        & $npm.Source @testArguments
        $exitCode = $LASTEXITCODE
    }
} finally {
    Pop-Location
}

exit $exitCode
