# Creates a timestamped backup copy of the project-card JSON data.
#
# Usage (from anywhere):   .\backup-data.ps1
#
# - Backups go to: backups\data-yyyyMMdd-HHmmss\  (git-ignored)
# - The source data is never modified or deleted.
# - Old backups are never deleted automatically.
# - Never touches .env or any other secret file.
$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot
$dataDir = Join-Path $projectRoot "data\case-studies"

if (-not (Test-Path $dataDir)) {
    Write-Host "ERROR: data directory not found: $dataDir" -ForegroundColor Red
    exit 1
}

$files = @(Get-ChildItem -Path $dataDir -File -Filter "*.json")
if ($files.Count -eq 0) {
    Write-Host "ERROR: no JSON files found in $dataDir" -ForegroundColor Red
    exit 1
}

$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$destination = Join-Path $projectRoot ("backups\data-" + $stamp)
New-Item -ItemType Directory -Force -Path $destination | Out-Null

foreach ($file in $files) {
    Copy-Item -Path $file.FullName -Destination (Join-Path $destination $file.Name)
}

# Website content (draft, published, revisions) and uploaded Media Library
# assets — included when present. .env is never copied.
foreach ($pair in @(@("data\site-content", "site-content"), @("data\site-assets", "site-assets"))) {
    $src = Join-Path $projectRoot $pair[0]
    if (Test-Path $src) {
        $dest = Join-Path $destination $pair[1]
        New-Item -ItemType Directory -Force -Path $dest | Out-Null
        Copy-Item -Path (Join-Path $src "*") -Destination $dest -Recurse -Force
    }
}

Write-Host ("Backup complete: " + $destination) -ForegroundColor Green
Write-Host ("Files backed up: " + $files.Count)
