[CmdletBinding()]
param(
    [Parameter(Mandatory)]
    [string] $MainProject,
    [switch] $CheckOnly,
    [switch] $Offline
)

$ErrorActionPreference = 'Stop'
$main = (Resolve-Path -LiteralPath $MainProject).Path
$geo = Split-Path -Parent $PSScriptRoot
$bundle = Join-Path $main 'model-core/build/distributions/ysm-model-core-sources.zip'
$options = @('--console=plain')
if ($Offline) { $options += '--offline' }

# Use each checkout's own wrapper and keep paths with spaces as one argument.
Push-Location -LiteralPath $main
try {
    & .\gradlew.bat -p model-core build @options
    if ($LASTEXITCODE -ne 0) { throw "Core build failed ($LASTEXITCODE)" }
} finally { Pop-Location }

Push-Location -LiteralPath $geo
try {
    $tasks = @('verifyModelCore')
    if (-not $CheckOnly) { $tasks = @('updateModelCore', 'test', 'jar') }
    & .\gradlew.bat @tasks "-PmodelCoreBundle=$bundle" @options
    if ($LASTEXITCODE -ne 0) { throw "GEO core verification failed ($LASTEXITCODE)" }
} finally { Pop-Location }
