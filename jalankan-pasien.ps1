param(
    [switch]$CekDatabase
)

$ErrorActionPreference = 'Stop'
$source = Join-Path $PSScriptRoot 'manajemen_pasien/src/main/java'
$driver = Join-Path $source 'com/pms/config/postgresql-42.7.15.jar'
$classes = Join-Path ([IO.Path]::GetTempPath()) ('pms-java-' + [guid]::NewGuid())
$files = @(Get-ChildItem -LiteralPath $source -Recurse -Filter '*.java' | ForEach-Object FullName)

if (!(Test-Path -LiteralPath $driver -PathType Leaf)) {
    throw "Driver JDBC tidak ditemukan di $driver"
}

if (!$env:PMS_DB_URL) {
    $env:PMS_DB_URL = 'jdbc:postgresql://localhost:5432/db_manajemen_sistem'
}
if (!$env:PMS_DB_USER) {
    $env:PMS_DB_USER = 'postgres'
}
$envFile = Join-Path $PSScriptRoot '.env'
if (!$env:PMS_DB_PASSWORD -and (Test-Path -LiteralPath $envFile)) {
    foreach ($line in Get-Content -LiteralPath $envFile -Encoding UTF8) {
        if ($line -cmatch '^PMS_DB_PASSWORD=(.+)$') {
            $env:PMS_DB_PASSWORD = $Matches[1].Trim().Trim("'")
            break
        }
    }
}
if (!$env:PMS_DB_PASSWORD) {
    $password = Read-Host 'Kata sandi PostgreSQL' -AsSecureString
    $env:PMS_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
}

New-Item -ItemType Directory -Path $classes | Out-Null
javac --release 11 -encoding UTF-8 -d $classes @files
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$mainArguments = @()
if ($CekDatabase) {
    $mainArguments += '--cek-database'
}
java -cp "$classes;$driver" com.pms.Main @mainArguments
exit $LASTEXITCODE
