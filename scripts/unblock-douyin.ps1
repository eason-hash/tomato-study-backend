# Unblock Douyin by removing entries from hosts file
$hostsFile = "$env:SystemRoot\System32\drivers\etc\hosts"
$marker = "# FOCUS-BLOCK-DOUYIN"

# Check if blocked
$content = Get-Content $hostsFile -Raw -ErrorAction SilentlyContinue
if (-not ($content -and $content.Contains($marker))) {
    Write-Host "Douyin not blocked"
    exit 0
}

# Remove block entries
$lines = Get-Content $hostsFile
$newLines = @()
$skip = false
foreach ($line in $lines) {
    if ($line.Trim() -eq $marker) {
        $skip = $true
        continue
    }
    if ($line.Trim() -eq "# END-FOCUS-BLOCK") {
        $skip = $false
        continue
    }
    if (-not $skip) {
        $newLines += $line
    }
}

Set-Content -Path $hostsFile -Value $newLines -Encoding UTF8
Write-Host "Douyin unblocked successfully"
