$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)

Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'BuiltBlur.java') `
    -Destination (Join-Path $root 'src/client/java/evil/hatred/api/utils/clickgui/render/renderers/impl/BuiltBlur.java') `
    -Force

Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'GuiMixin.java') `
    -Destination (Join-Path $root 'src/client/java/evil/hatred/mixins/render/GuiMixin.java') `
    -Force

Write-Host 'Restored blur frame-cache backup files.'
