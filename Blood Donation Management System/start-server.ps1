# Blood Donation Management System - Start Server

Write-Host "======================================" -ForegroundColor Green
Write-Host "Starting Blood Donation Management System" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Green
Write-Host ""

# Get local IP
$ipv4 = (Get-NetIPConfiguration | Where-Object {$_.IPv4DefaultGateway -ne $null} | Select-Object -ExpandProperty IPv4Address).IPAddress
if (-not $ipv4) {
    $ipv4 = "10.108.139.53"  # fallback from earlier ipconfig
}

Write-Host "ACCESS LINKS:" -ForegroundColor Cyan
Write-Host ""
Write-Host "COMPUTER (this machine):" -ForegroundColor Yellow
Write-Host "   http://localhost:8080/" -ForegroundColor White
Write-Host ""
Write-Host "PHONE (same WiFi):" -ForegroundColor Yellow
Write-Host "   http://$($ipv4):8080/" -ForegroundColor White
Write-Host ""
Write-Host "======================================" -ForegroundColor Green
Write-Host "Starting Jetty Server on port 8080..." -ForegroundColor Green
Write-Host "Press Ctrl+C to stop the server" -ForegroundColor Yellow
Write-Host "======================================" -ForegroundColor Green
Write-Host ""

# Start Jetty
mvn jetty:run
