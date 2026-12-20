param([string]$BaseUrl = "http://localhost:8080")

$ErrorActionPreference = "Stop"
$BASE_URL   = $BaseUrl.TrimEnd('/')
$DIST       = "dist"
$STATIC_SRC = "src\main\resources\static"

try {
    Invoke-WebRequest -Uri "$BASE_URL/" -UseBasicParsing -TimeoutSec 5 | Out-Null
} catch {
    Write-Host "ERROR: Spring Boot is not running at $BASE_URL" -ForegroundColor Red
    exit 1
}

Write-Host "Cleaning $DIST..." -ForegroundColor Cyan
if (Test-Path $DIST) { Remove-Item -Recurse -Force $DIST }
New-Item -ItemType Directory -Force -Path $DIST | Out-Null

if (Test-Path $STATIC_SRC) {
    Copy-Item -Recurse "$STATIC_SRC\*" "$DIST\"
}

# The Tailwind source input file is a build-time artifact and is never
# needed by the public site.
Remove-Item -Force -ErrorAction SilentlyContinue (Join-Path $DIST "css\tailwind-input.css")

function Remove-AdminLink([string]$html) {
    return ($html -replace '<a[^>]*href="/admin/login"[^>]*>.*?</a>', '')
}

$response = Invoke-WebRequest -Uri "$BASE_URL/" -UseBasicParsing
$html = Remove-AdminLink $response.Content
Set-Content -Path "$DIST\index.html" -Value $html -Encoding UTF8 -NoNewline

# --- Custom 404 page ---------------------------------------------------
# Fetch the themed not-found view from a permitted route that is guaranteed
# to 404 (/projects/... has no controller). Request HTML explicitly so the
# error/404 template is rendered instead of a JSON error body.
$probe = [System.Net.HttpWebRequest]::Create("$BASE_URL/projects/__not_found_probe__")
$probe.Accept = "text/html"
$probe.AllowAutoRedirect = $false
$probe.Timeout = 5000
try {
    $probeResponse = $probe.GetResponse()
} catch [System.Net.WebException] {
    $probeResponse = $_.Exception.Response
}
if ($null -eq $probeResponse -or [int]$probeResponse.StatusCode -ne 404) {
    Write-Host "ERROR: expected a 404 response from the not-found probe." -ForegroundColor Red
    exit 1
}
$reader = New-Object System.IO.StreamReader($probeResponse.GetResponseStream())
try { $notFoundHtml = $reader.ReadToEnd() } finally { $reader.Dispose(); $probeResponse.Close() }
$notFoundHtml = Remove-AdminLink $notFoundHtml
if ([string]::IsNullOrWhiteSpace($notFoundHtml) -or $notFoundHtml -notmatch 'Back to Portfolio') {
    Write-Host "ERROR: 404 probe did not return the themed not-found page." -ForegroundColor Red
    exit 1
}
Set-Content -Path "$DIST\404.html" -Value $notFoundHtml -Encoding UTF8 -NoNewline

# --- Theme stylesheet (published design tokens) -------------------------
$theme = Invoke-WebRequest -Uri "$BASE_URL/css/theme.css" -UseBasicParsing
if ([string]::IsNullOrWhiteSpace($theme.Content) -or $theme.Content -notmatch ':root') {
    Write-Host "ERROR: /css/theme.css did not return the generated theme." -ForegroundColor Red
    exit 1
}
Set-Content -Path "$DIST\css\theme.css" -Value $theme.Content -Encoding UTF8 -NoNewline

# --- Media: copy ONLY images referenced by the exported (published) pages
$problems = @()
$mediaRefs = [System.Collections.Generic.HashSet[string]]::new()
Get-ChildItem -Path $DIST -Recurse -File -Filter "*.html" | ForEach-Object {
    $htmlText = Get-Content -Path $_.FullName -Raw
    [regex]::Matches($htmlText, '/media/(img-[a-z0-9.-]+\.(jpg|png|webp))') | ForEach-Object { [void]$mediaRefs.Add($_.Groups[1].Value) }
}
if ($mediaRefs.Count -gt 0) {
    New-Item -ItemType Directory -Force -Path (Join-Path $DIST "media") | Out-Null
    foreach ($m in $mediaRefs) {
        $src = Join-Path "data\site-assets" $m
        if (-not (Test-Path $src)) {
            $problems += "Referenced media file is missing from data\site-assets: $m"
        } else {
            Copy-Item -Force -Path $src -Destination (Join-Path "$DIST\media" $m)
        }
    }
}

# --- Guard checks: nothing private may reach the public export ---------

if (-not (Test-Path (Join-Path $DIST "404.html"))) {
    $problems += "dist\404.html was not generated"
}

Get-ChildItem -Path $DIST -Recurse -File -Filter "*.html" | ForEach-Object {
    $htmlText = Get-Content -Path $_.FullName -Raw
    if ($htmlText -match '/admin') {
        $relative = $_.FullName.Substring((Get-Location).Path.Length + 1)
        $problems += "$relative still references an /admin route"
    }
}
if (Test-Path (Join-Path $DIST ".env")) {
    $problems += "dist\.env must never exist"
}

$textExtensions = @(".html", ".css", ".js", ".txt", ".json", ".svg")
Get-ChildItem -Recurse -File $DIST | Where-Object { $textExtensions -contains $_.Extension } | ForEach-Object {
    $text = Get-Content -Path $_.FullName -Raw
    if ($text -and ($text -match 'ADMIN_PASSWORD_HASH' -or $text -match '\$2[aby]\$\d{2}\$')) {
        $relative = $_.FullName.Substring((Get-Location).Path.Length + 1)
        $problems += "Credential-like content found in $relative"
    }
}

if ($problems.Count -gt 0) {
    Write-Host "EXPORT VERIFICATION FAILED:" -ForegroundColor Red
    $problems | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    exit 1
}

Write-Host "Export complete: $DIST\index.html, $DIST\404.html, $DIST\css\theme.css" -ForegroundColor Green
Write-Host "Guard checks passed: no /admin references and no credential-like content in $DIST." -ForegroundColor Green