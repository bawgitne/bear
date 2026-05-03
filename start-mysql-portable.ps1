$mysqlRoot = 'C:\Users\THAI\Downloads\mysql-9.6.0-winx64\mysql-9.6.0-winx64'
$mysqld = Join-Path $mysqlRoot 'bin\mysqld.exe'
$config = Join-Path $mysqlRoot 'my.ini'
$log = Join-Path $mysqlRoot 'mysql-portable.log'
$err = Join-Path $mysqlRoot 'mysql-portable.err.log'

$existing = Get-NetTCPConnection -LocalPort 3306 -ErrorAction SilentlyContinue |
    Where-Object { $_.State -eq 'Listen' }

if ($existing) {
    Write-Host 'MySQL is already listening on port 3306.'
    return
}

Start-Process -FilePath $mysqld `
    -ArgumentList @("--defaults-file=$config", '--console') `
    -WorkingDirectory $mysqlRoot `
    -RedirectStandardOutput $log `
    -RedirectStandardError $err `
    -WindowStyle Hidden

Start-Sleep -Seconds 5
Get-NetTCPConnection -LocalPort 3306 -ErrorAction SilentlyContinue |
    Select-Object LocalAddress, LocalPort, State, OwningProcess
