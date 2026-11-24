$base = "http://localhost:8080"
function Call($method, $path, $body, $sess) {
  $p = @{ Uri = "$base$path"; Method = $method; UseBasicParsing = $true; ContentType = "application/json"; WebSession = $sess }
  if ($body) { $p.Body = ($body | ConvertTo-Json) }
  try { $r = Invoke-WebRequest @p; return @{ code = [int]$r.StatusCode; body = ($r.Content | ConvertFrom-Json) } }
  catch { $resp = $_.Exception.Response; $txt = ""; if ($resp) { $txt = (New-Object IO.StreamReader($resp.GetResponseStream())).ReadToEnd() }; return @{ code = [int]$resp.StatusCode; body = $txt } }
}
function Otp($email) { $r = Call GET ("/api/mailbox?email=" + [uri]::EscapeDataString($email)) $null $null; $m = $r.body | Where-Object { $_.type -eq "OTP" } | Select-Object -First 1; if ($m.body -match "verification code is (\d{6})") { return $Matches[1] } }
$sfx = Get-Random -Maximum 99999
$u = @()
foreach ($n in 1..3) {
  $email = "t$n.$sfx@example.com"; $sess = New-Object Microsoft.PowerShell.Commands.WebRequestSession
  $r = Call POST "/api/auth/register" @{ name = "Tester $n"; hkid = "T$sfx$n(1)"; phone = "6000000$n"; email = $email; password = "Passw0rd!$n" } $null
  "register $n -> $($r.code)"
  $code = Otp $email
  $v = Call POST "/api/auth/verify" @{ email = $email; code = $code } $null
  "verify $n -> $($v.code)"
  $l = Call POST "/api/auth/login" @{ email = $email; password = "Passw0rd!$n" } $sess
  "login $n -> $($l.code) role=$($l.body.role)"
  $u += ,@($email, $sess)
}
$adm = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$l = Call POST "/api/auth/login" @{ email = "admin@cis.edu.hk"; password = "Admin#12345" } $adm
"admin login -> $($l.code) role=$($l.body.role)"
$pl = Call GET "/api/programmes/places" $null $null
"places -> $($pl.code) count=$($pl.body.Count)"
$closedPlace = $pl.body | Where-Object { $_.programmeCode -eq 'DSE' -and $_.level -eq 'S2' }; $closedId = $closedPlace.id
$null = Call POST "/api/admin/programme-places/$closedId" @{ deadline = "2026-11-01"; capacity = $closedPlace.capacity } $adm
$code = if ($env:SAS_CODE) { $env:SAS_CODE } else { "DSE" }; $lvl = if ($env:SAS_LEVEL) { $env:SAS_LEVEL } else { "S1" }; $orig = $pl.body | Where-Object { $_.programmeCode -eq $code -and $_.level -eq $lvl }; $s1 = $orig.id
"DSE S1=$s1 DSE S2(closed)=$closedId"
$a = Call POST "/api/applications" @{ programmePlaceId = $closedId } $u[0][1]; "apply closed -> $($a.code) $($a.body.error)"
$null = Call POST "/api/admin/programme-places/$closedId" @{ deadline = $closedPlace.deadline; capacity = $closedPlace.capacity } $adm
$ids = @()
foreach ($i in 0..2) { $a = Call POST "/api/applications" @{ programmePlaceId = $s1 } $u[$i][1]; "apply $i -> $($a.code) status=$($a.body.status)"; $ids += $a.body.id }
$d = Call POST "/api/applications" @{ programmePlaceId = $s1 } $u[0][1]; "duplicate apply -> $($d.code) $($d.body.error)"
$e = Call POST "/api/admin/applications/$($ids[0])/decision" @{ status = "SUCCESS" } $adm; "decide before deadline (E06) -> $($e.code) $($e.body.error)"
$m = Call GET "/api/admin/applications" $null $u[0][1]; "member on admin api -> $($m.code)"
$pu = Call POST "/api/admin/programme-places/$s1" @{ deadline = "2026-11-20"; capacity = 2 } $adm; "set deadline past -> $($pu.code) cap=$($pu.body.capacity)"
$x = Call POST "/api/admin/applications/$($ids[0])/decision" @{ status = "SUCCESS" } $adm; "decide 1 SUCCESS -> $($x.code)"
$x = Call POST "/api/admin/applications/$($ids[1])/decision" @{ status = "SUCCESS" } $adm; "decide 2 SUCCESS -> $($x.code)"
$x = Call POST "/api/admin/applications/$($ids[2])/decision" @{ status = "SUCCESS" } $adm; "decide 3 SUCCESS over capacity (E03) -> $($x.code) $($x.body.error)"
$x = Call POST "/api/admin/applications/$($ids[2])/decision" @{ status = "WAIT" } $adm; "decide 3 WAIT -> $($x.code)"
$mine = Call GET "/api/applications/mine" $null $u[0][1]; "mine before release -> status=$($mine.body[0].status) released=$($mine.body[0].released) name=$($mine.body[0].programmeName)"
foreach ($i in 0..2) { $x = Call POST "/api/admin/applications/$($ids[$i])/release" $null $adm; "release $i -> $($x.code)" }
$mine = Call GET "/api/applications/mine" $null $u[0][1]; "mine after release -> status=$($mine.body[0].status) offer=$($mine.body[0].offerStatus) reply=$($mine.body[0].offerReplyDeadline)"
$x = Call POST "/api/applications/$($ids[0])/accept" $null $u[0][1]; "accept 0 -> $($x.code) $($x.body.offerStatus)"
$x = Call POST "/api/applications/$($ids[1])/reject" $null $u[1][1]; "reject 1 -> $($x.code) $($x.body.offerStatus)"
$x = Call POST "/api/admin/programme-places/$s1/promote" $null $adm; "promote -> $($x.code) $($x.body | ConvertTo-Json -Compress)"
$mine = Call GET "/api/applications/mine" $null $u[2][1]; "wait member now -> status=$($mine.body[0].status) offer=$($mine.body[0].offerStatus)"
# Email requirements from the brief: OTP, application acknowledgement, result, status change (Wait -> Success)
foreach ($i in 0..2) {
  $mb = Call GET ("/api/mailbox?email=" + [uri]::EscapeDataString($u[$i][0])) $null $u[$i][1]
  "mailbox $i -> " + (($mb.body | ForEach-Object { $_.type }) -join ",")
}
$null = Call POST "/api/admin/programme-places/$s1" @{ deadline = $orig.deadline; capacity = $orig.capacity } $adm
"reset deadline done"
foreach ($pg in "index","school-info","login","register","dashboard","apply","offer","admin","mailbox") { $r = Invoke-WebRequest "$base/$pg.html" -UseBasicParsing; "$pg.html -> $($r.StatusCode)" }






