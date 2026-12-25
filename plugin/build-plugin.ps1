# Compile et empaquette le plugin externe, puis le charge a chaud.
#   .\plugin\build-plugin.ps1
$ErrorActionPreference = 'Stop'
$racine = Split-Path -Parent $PSScriptRoot
$source = Join-Path $PSScriptRoot 'ma'
$out = Join-Path $PSScriptRoot 'out'
$jar = Join-Path $out 'plugin-crypto.jar'

Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force $out | Out-Null

$fichiers = Get-ChildItem $source -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -cp (Join-Path $racine 'target/classes') -d $out $fichiers
Copy-Item -Recurse (Join-Path $PSScriptRoot 'META-INF') $out
Push-Location $out
jar cf $jar 'ma' 'META-INF'
Pop-Location

Write-Host "[plugin] $jar construit"
java -cp (Join-Path $racine 'target/classes') ma.uca.mlia.reflexion.DemoPlugin $jar