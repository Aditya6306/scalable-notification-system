param([Parameter(Mandatory=$true)][string]$ApiKey,[int]$Requests=20,[string]$BaseUrl="http://localhost:8080")
# Read-only requests: no real emails are sent.
$headers=@{"X-API-Key"=$ApiKey}
$counts=@{}
$timer=[Diagnostics.Stopwatch]::StartNew()
for($i=0;$i -lt $Requests;$i++){
  try { $r=Invoke-WebRequest -Uri "$BaseUrl/api/v1/notifications/00000000-0000-0000-0000-000000000000" -Headers $headers -UseBasicParsing -ErrorAction Stop; $code=[int]$r.StatusCode }
  catch { if($_.Exception.Response){$code=[int]$_.Exception.Response.StatusCode}else{$code=0} }
  $counts[$code]=1+$counts[$code]
}
$timer.Stop()
$counts
"Elapsed seconds: $($timer.Elapsed.TotalSeconds)"
