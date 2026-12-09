<#
Contact sheet for design review: tiles matching renders into one PNG.
  powershell -File contact.ps1 -Pattern 'SCR-TOL-*__ar__light.png' -Out C:\tmp\tol.png [-Cols 5] [-Tile 300]
#>
param([string]$Pattern, [string]$Out, [string]$Level = 'level_01_current_ui_refinement', [int]$Cols = 5, [int]$Tile = 300)
Add-Type -AssemblyName System.Drawing
$dir = Join-Path (Split-Path $PSScriptRoot -Parent) "$Level\screens"
$files = Get-ChildItem $dir -Filter $Pattern | Sort-Object Name
if (-not $files) { throw "no files match $Pattern" }
$th = [int]($Tile * 852 / 393); $cap = 34
$rows = [Math]::Ceiling($files.Count / $Cols)
$bmp = New-Object System.Drawing.Bitmap ($Cols * ($Tile + 12) + 12), ($rows * ($th + $cap + 12) + 12)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.InterpolationMode = 'HighQualityBicubic'; $g.Clear([System.Drawing.Color]::FromArgb(40, 44, 48))
$font = New-Object System.Drawing.Font 'Segoe UI', 10, ([System.Drawing.FontStyle]::Bold)
$i = 0
foreach ($f in $files) {
  $x = 12 + ($i % $Cols) * ($Tile + 12); $y = 12 + [Math]::Floor($i / $Cols) * ($th + $cap + 12)
  $img = [System.Drawing.Image]::FromFile($f.FullName)
  $g.DrawImage($img, $x, $y + $cap, $Tile, $th); $img.Dispose()
  $label = ($f.BaseName -replace '__ar__light$', '') -replace '__', ' · '
  $g.DrawString($label, $font, [System.Drawing.Brushes]::White, [System.Drawing.RectangleF]::new($x, $y + 2, $Tile, $cap))
  $i++
}
$bmp.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png); $g.Dispose(); $bmp.Dispose()
"$($files.Count) tiles -> $Out"
