$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)

Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'BuiltTexture.java') `
    -Destination (Join-Path $root 'src/client/java/evil/hatred/api/utils/clickgui/render/renderers/impl/BuiltTexture.java') `
    -Force

Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Tags.java') `
    -Destination (Join-Path $root 'src/client/java/evil/hatred/client/modules/impl/render/Tags.java') `
    -Force

Write-Host 'Restored optimization backup files.'
