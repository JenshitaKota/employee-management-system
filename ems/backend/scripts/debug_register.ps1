$uri='http://localhost:8081/api/auth/register'
$body = @{
  fullName='Smoke Tester'
  email='smoke+1@example.com'
  password='Pass123!'
  department='Engineering'
  designation='Developer'
} | ConvertTo-Json

try {
  $r = Invoke-RestMethod -Uri $uri -Method Post -Body $body -ContentType 'application/json' -ErrorAction Stop
  Write-Host 'OK:'
  $r | ConvertTo-Json
} catch {
  $resp = $_.Exception.Response
  if ($resp -ne $null) {
    $sr = New-Object System.IO.StreamReader($resp.GetResponseStream())
    $text = $sr.ReadToEnd()
    Write-Host 'ERROR BODY:'
    Write-Host $text
  } else {
    Write-Host 'NO RESPONSE'
  }
  exit 1
}
