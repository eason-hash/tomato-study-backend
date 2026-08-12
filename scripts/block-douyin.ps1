# Block Douyin by adding entries to hosts file
$hostsFile = "$env:SystemRoot\System32\drivers\etc\hosts"
$marker = "# FOCUS-BLOCK-DOUYIN"
$domains = @(
    "www.douyin.com",
    "douyin.com",
    "www.amemv.com",
    "m.douyin.com",
    "www.snssdk.com",
    "lf.snssdk.com"
)

# Check if already blocked
$content = Get-Content $hostsFile -Raw -ErrorAction SilentlyContinue
if ($content -and $content.Contains($marker)) {
    Write-Host "Douyin already blocked"
    exit 0
}

# Add block entries
Add-Content -Path $hostsFile -Value ""
Add-Content -Path $hostsFile -Value $marker
foreach ($domain in $domains) {
    Add-Content -Path $hostsFile -Value "127.0.0.1 $domain"
    Add-Content -Path $hostsFile -Value "0.0.0.0 $domain"
}
Add-Content -Path $hostsFile -Value "# END-FOCUS-BLOCK"

Write-Host "Douyin blocked successfully"
