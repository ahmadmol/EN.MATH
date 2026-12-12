<#
EN.MATH design studio — one command builds everything.
  powershell -File UI_UX_DESIGNER/studio/build.ps1 -Level level_01_current_ui_refinement [-Only SCR-HOME-01] [-Parallel 4]
Steps: tokens.json -> css/tokens.css ; regenerate app.html ; read catalog from the page ; render PNGs with headless Chrome ; write MANIFEST.csv (+ sha256).
#>
param(
  [string]$Level = 'level_01_current_ui_refinement',
  [string]$Only = '',
  [int]$Parallel = 4,
  [double]$Scale = 2,
  [switch]$NoManifest   # parallel builders render only; the owner rebuilds the manifest once
)
$ErrorActionPreference = 'Stop'
$studio = $PSScriptRoot
$root = Split-Path $studio -Parent
$chrome = @('C:\Program Files\Google\Chrome\Application\chrome.exe', 'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe') | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $chrome) { throw 'No Chrome/Edge found' }

function Write-Shared([string]$path, [string]$text) {   # concurrent builders write identical generated files; retry on a sharing lock
  for ($n = 0; $n -lt 20; $n++) { try { [System.IO.File]::WriteAllText($path, $text, (New-Object System.Text.UTF8Encoding $false)); return } catch { Start-Sleep -Milliseconds (100 + (Get-Random 300)) } }
  throw "could not write $path"
}

# 1) tokens.json -> tokens.css
$tok = Get-Content "$studio\tokens.json" -Raw -Encoding UTF8 | ConvertFrom-Json
$css = New-Object System.Text.StringBuilder
[void]$css.AppendLine('/* GENERATED from tokens.json by build.ps1 — do not edit */')
[void]$css.AppendLine(":root { --margin: $($tok.screenMargin)px; --r-xs: $($tok.shape.xs)px; --r-sm: $($tok.shape.sm)px; --r-md: $($tok.shape.md)px; --r-lg: $($tok.shape.lg)px; --elev-card: $($tok.elevation.card); --elev-float: $($tok.elevation.float); }")
foreach ($scheme in $tok.color.PSObject.Properties) {
  $parts = $scheme.Name.Split('-')   # g9-light
  $sel = "body.stage-$($parts[0]).theme-$($parts[1])"
  $vars = ($scheme.Value.PSObject.Properties | ForEach-Object { "--$($_.Name): $($_.Value);" }) -join ' '
  [void]$css.AppendLine("$sel { $vars color-scheme: $($parts[1]); }")
}
Write-Shared (Join-Path $studio 'css/tokens.css') $css.ToString()

# 2) app.html with every screen script
$scripts = Get-ChildItem "$studio\js\screens\*.js" | Sort-Object Name | ForEach-Object { "<script src=`"js/screens/$($_.Name)`"></script>" }
$html = @"
<!DOCTYPE html>
<html lang="ar" dir="ltr"><head><meta charset="utf-8"><meta name="viewport" content="width=393">
<link rel="stylesheet" href="css/tokens.css"><link rel="stylesheet" href="css/studio.css">
<script src="js/kit.js"></script>
$($scripts -join "`n")
</head><body></body></html>
"@
Write-Shared (Join-Path $studio 'app.html') $html
$base = 'file:///' + ($studio -replace '\\', '/') + '/app.html'

# 3) catalog
$prof = Join-Path $env:TEMP "enmath-studio-chrome-$PID"   # per-run profiles: concurrent builds never share a Chrome profile
$domFile = Join-Path $env:TEMP "enmath-studio-catalog-$PID.html"
Start-Process -FilePath $chrome -Wait -NoNewWindow -RedirectStandardOutput $domFile -RedirectStandardError "$domFile.err" -ArgumentList @('--headless=new', '--disable-gpu', '--no-first-run', "--user-data-dir=$prof-cat", '--virtual-time-budget=3000', '--dump-dom', "$base`?catalog=1")
$dom = [System.IO.File]::ReadAllText($domFile, [System.Text.Encoding]::UTF8)
$json = ([regex]::Match($dom, '<pre id="catalog">(.*?)</pre>', 'Singleline')).Groups[1].Value
if (-not $json) { throw "Catalog is empty; check $domFile.err for script errors" }
$json = [System.Net.WebUtility]::HtmlDecode($json)
$catalog = $json | ConvertFrom-Json
if ($Only) { $catalog = $catalog | Where-Object { $_.id -like $Only } }

# 4) jobs: every state in ar-light + ar-dark; en-light where the screen asks for it; extra variants on request
$out = Join-Path $root "$Level\screens"
New-Item -ItemType Directory -Force $out | Out-Null
$jobs = foreach ($c in $catalog) {
  $vs = @(@{lang = 'ar'; theme = 'light'; fs = 1 }, @{lang = 'ar'; theme = 'dark'; fs = 1 })
  if ($c.variants) {
    foreach ($v in $c.variants) {
      switch ($v) { 'en' { $vs += @{lang = 'en'; theme = 'light'; fs = 1 } } 'en-dark' { $vs += @{lang = 'en'; theme = 'dark'; fs = 1 } } 'fs2' { $vs += @{lang = 'ar'; theme = 'light'; fs = 2 } } 'plex' { $vs += @{lang = 'ar'; theme = 'light'; fs = 1; font = 'plex' } } 'plex-fs2' { $vs += @{lang = 'ar'; theme = 'light'; fs = 2; font = 'plex' } } 'plex-dark' { $vs += @{lang = 'ar'; theme = 'dark'; fs = 1; font = 'plex' } } }
    }
  }
  foreach ($v in $vs) {
    $font = if ($v.font) { $v.font } else { 'readex' }
    $suffix = $(if ($v.fs -ne 1) { "__fs$($v.fs)" } else { '' }) + $(if ($font -ne 'readex') { "__$font" } else { '' })
    $name = "$($c.id)__$($c.state)__$($v.lang)__$($v.theme)$suffix.png"
    [pscustomobject]@{ id = $c.id; state = $c.state; stage = $c.stage; group = $c.group; title = $c.title; lang = $v.lang; theme = $v.theme; fs = $v.fs; font = $font; file = $name
      url = "$base`?s=$($c.id)&st=$($c.state)&lang=$($v.lang)&theme=$($v.theme)&fs=$($v.fs)&font=$font" }
  }
}
Write-Host "Rendering $($jobs.Count) images with $Parallel workers..."
$sw = [Diagnostics.Stopwatch]::StartNew()
$chunks = @{}; $i = 0
foreach ($j in $jobs) { $k = $i % $Parallel; if (-not $chunks[$k]) { $chunks[$k] = New-Object System.Collections.ArrayList }; [void]$chunks[$k].Add($j); $i++ }
$ps = foreach ($k in $chunks.Keys) {
  Start-Job -ArgumentList $chrome, $out, "$prof-$k", $Scale, ($chunks[$k] | Select-Object file, url) -ScriptBlock {
    param($chrome, $out, $prof, $scale, $list)
    # Headless Chrome clamps small windows (393 wide -> 491 viewport, offset crop). Render a 600x1000 window,
    # whose viewport origin is the image origin (probed), then crop the 393x852 body exactly.
    Add-Type -AssemblyName System.Drawing
    $w = [int][Math]::Round(393 * $scale); $h = [int][Math]::Round(852 * $scale)
    foreach ($j in $list) {
      $raw = "$out\$($j.file).raw.png"
      Start-Process -FilePath $chrome -Wait -NoNewWindow -RedirectStandardError "$prof.err" -RedirectStandardOutput "$prof.out" -ArgumentList @('--headless=new', '--disable-gpu', '--hide-scrollbars', '--no-first-run', "--user-data-dir=$prof", '--window-size=600,1000', "--force-device-scale-factor=$scale", '--virtual-time-budget=2500', "--screenshot=$raw", $j.url)
      if (Test-Path $raw) {
        $src = New-Object System.Drawing.Bitmap $raw
        $dst = $src.Clone((New-Object System.Drawing.Rectangle 0, 0, $w, $h), $src.PixelFormat)
        $dst.Save("$out\$($j.file)", [System.Drawing.Imaging.ImageFormat]::Png)
        $dst.Dispose(); $src.Dispose(); Remove-Item $raw
      }
    }
  }
}
$ps | Wait-Job | Receive-Job | Out-Null; $ps | Remove-Job
Write-Host ("Rendered in {0:n0}s" -f $sw.Elapsed.TotalSeconds)

# 5) manifest (merge with existing rows for screens not rebuilt)
if ($NoManifest) { Write-Host 'Manifest skipped (-NoManifest)'; return }
$manifest = Join-Path $root "$Level\MANIFEST.csv"
$rows = @{}
if (Test-Path $manifest) { Import-Csv $manifest | ForEach-Object { $rows[$_.file] = $_ } }
foreach ($j in $jobs) {
  $p = Join-Path $out $j.file
  if (Test-Path $p) {
    $h = (Get-FileHash $p -Algorithm SHA256).Hash.ToLower()
    $rows[$j.file] = [pscustomobject]@{ id = $j.id; state = $j.state; stage = $j.stage; group = $j.group; title = $j.title; lang = $j.lang; theme = $j.theme; fs = $j.fs; font = $j.font; file = "screens/$($j.file)" -replace '^screens/', ''; sha256 = $h }
  } else { Write-Warning "missing $($j.file)" }
}
$rows.Values | Sort-Object id, state, lang, theme, fs | Export-Csv $manifest -NoTypeInformation -Encoding UTF8
Write-Host "Manifest: $manifest ($($rows.Count) rows)"
