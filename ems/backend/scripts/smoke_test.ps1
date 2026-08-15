$base = if ($env:SMOKE_API_BASE) { $env:SMOKE_API_BASE } else { 'http://localhost:8081/api' }
$email='smoke+1@example.com'
$password='Pass123!'

$regBody = @{
  fullName='Smoke Tester'
  email=$email
  password=$password
  department='Engineering'
  designation='Developer'
} | ConvertTo-Json

try {
  $reg = Invoke-RestMethod -Uri "$base/auth/register" -Method Post -Body $regBody -ContentType 'application/json' -ErrorAction Stop
  Write-Host "REGISTERED employeeId=$($reg.employeeId)"
} catch {
  Write-Host "REGISTER FAILED: $($_.Exception.Message)"
  exit 1
}

$loginBody = @{ email=$email; password=$password } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "$base/auth/login" -Method Post -Body $loginBody -ContentType 'application/json'
$token = $login.token
Write-Host "LOGGED IN token length: $($token.Length)"

$headers = @{ Authorization = "Bearer $token" }
$empId = $reg.employeeId

$checkin = Invoke-RestMethod -Uri "$base/attendance/$empId/check-in" -Method Post -Headers $headers
Write-Host "CHECKIN OK id=$($checkin.id)"

Start-Sleep -Seconds 1

$checkout = Invoke-RestMethod -Uri "$base/attendance/$empId/check-out" -Method Post -Headers $headers
Write-Host "CHECKOUT OK id=$($checkout.id)"

$leaveBody = @{ startDate=(Get-Date).AddDays(1).ToString('yyyy-MM-dd'); endDate=(Get-Date).AddDays(2).ToString('yyyy-MM-dd'); reason='Smoke test leave' } | ConvertTo-Json
$leave = Invoke-RestMethod -Uri "$base/leave/apply/$empId" -Method Post -Body $leaveBody -Headers $headers -ContentType 'application/json'
Write-Host "LEAVE APPLIED id=$($leave.id)"

Write-Host 'SMOKE TEST COMPLETE'
exit 0
