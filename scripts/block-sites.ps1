param(
    [Parameter(Mandatory=$true)]
    [string[]]$Domains
)

$hostsFile = "$env:SystemRoot\System32\drivers\etc\hosts"
$marker = "# FOCUS-BLOCK-SITES"

# Check if already blocked
$content = Get-Content $hostsFile -Raw -ErrorAction SilentlyContinue
if ($content -and $content.Contains($marker)) {
    Write-Host "Sites already blocked. Remove first."
    exit 1
}

# Add block entries
Add-Content -Path $hostsFile -Value ""
Add-Content -Path $hostsFile -Value $marker
foreach ($domain in $Domains) {
    Add-Content -Path $hostsFile -Value "127.0.0.1 $domain"
    Add-Content -Path $hostsFile -Value "0.0.0.0 $domain"
}
Add-Content -Path $hostsFile -Value "# END-FOCUS-BLOCK"

Write-Host "Blocked $($Domains.Count) domains"
