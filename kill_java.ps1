Get-Process -Name java -ErrorAction SilentlyContinue | ForEach-Object { Write-Host ("Killing java PID {0}" -f $_.Id); Stop-Process -Id $_.Id -Force }
Write-Host 'Done'