# Connects adb to the owner's phone over its hotspot, without a cable.
# The hotspot address changes between sessions, so the phone is found from the
# laptop's Wi-Fi neighbour table (the phone is the gateway, or a reachable 10.x host).
# Works until the phone restarts; after a restart run it once with the cable in:
# it switches wireless back on by itself.
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

# Cable in: turn the wireless port on first (lost at every phone restart).
$usb = & $adb devices | Select-String '^\S+\s+device$' | Where-Object { $_ -notmatch ':' -and $_ -notmatch 'emulator' }
if ($usb) {
    $serial = ($usb[0] -split '\s+')[0]
    & $adb -s $serial tcpip 5555 | Out-Null
    Start-Sleep -Seconds 3
}

$gateway = (Get-NetIPConfiguration | Where-Object { $_.IPv4DefaultGateway }).IPv4DefaultGateway.NextHop
$neighbours = Get-NetNeighbor -AddressFamily IPv4 -InterfaceAlias Wi-Fi -ErrorAction SilentlyContinue |
    Where-Object { $_.State -in 'Reachable', 'Stale', 'Delay' -and $_.IPAddress -notmatch '\.255$' } |
    Select-Object -ExpandProperty IPAddress
foreach ($ip in @($gateway) + $neighbours | Select-Object -Unique) {
    if (-not $ip) { continue }
    $out = & $adb connect "${ip}:5555" 2>&1
    if ($out -match 'connected to') {
        Write-Output "Phone connected at ${ip}:5555"
        exit 0
    }
}
Write-Output "Phone not found. If it restarted, plug in the company cable once and run this again."
exit 1
