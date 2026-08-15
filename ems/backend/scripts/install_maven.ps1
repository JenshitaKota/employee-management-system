$version = '3.9.5'
$zipUrl = "https://archive.apache.org/dist/maven/maven-3/$version/binaries/apache-maven-$version-bin.zip"
$tmp = Join-Path $env:TEMP "apache-maven-$version.zip"
Invoke-WebRequest -Uri $zipUrl -OutFile $tmp -UseBasicParsing
Expand-Archive -LiteralPath $tmp -DestinationPath $env:USERPROFILE -Force
Remove-Item $tmp -ErrorAction Ignore
$installDir = Join-Path $env:USERPROFILE "apache-maven-$version"
setx M2_HOME $installDir
$old = [Environment]::GetEnvironmentVariable('Path','User')
if ($old -notlike "*apache-maven-$version\\bin*") {
    [Environment]::SetEnvironmentVariable('Path', $old + ';' + (Join-Path $installDir 'bin'), 'User')
}
Write-Output "Maven installed to: $installDir"
Write-Output "You may need to restart your terminal for PATH changes to take effect."