param(
    [Parameter(Mandatory = $true)]
    [string]$ServerJar,

    [Parameter(Mandatory = $true)]
    [string]$PluginJar,

    [Parameter(Mandatory = $true)]
    [string]$WorkDirectory,

    [Parameter(Mandatory = $true)]
    [string]$JavaExecutable,

    [string]$ExpectedServerPattern = "",
    [string]$ExpectedVersion = "3.5.1",
    [int]$StartupTimeoutSeconds = 240
)

$ErrorActionPreference = "Stop"

$serverPath = (Resolve-Path -LiteralPath $ServerJar).Path
$pluginPath = (Resolve-Path -LiteralPath $PluginJar).Path
$javaPath = (Resolve-Path -LiteralPath $JavaExecutable).Path
$workPath = [System.IO.Path]::GetFullPath($WorkDirectory)
$pluginsPath = Join-Path $workPath "plugins"

[System.IO.Directory]::CreateDirectory($workPath) | Out-Null
[System.IO.Directory]::CreateDirectory($pluginsPath) | Out-Null
$metricsPath = Join-Path $pluginsPath "bStats"
[System.IO.Directory]::CreateDirectory($metricsPath) | Out-Null
[System.IO.File]::WriteAllText((Join-Path $metricsPath "config.yml"), "enabled: false`n")
[System.IO.File]::WriteAllText((Join-Path $workPath "eula.txt"), "eula=true`n")
[System.IO.File]::WriteAllText(
    (Join-Path $workPath "server.properties"),
    "online-mode=false`nserver-ip=127.0.0.1`nserver-port=0`nview-distance=2`nsimulation-distance=2`nspawn-protection=0`n"
)
[System.IO.File]::Copy($pluginPath, (Join-Path $pluginsPath ([System.IO.Path]::GetFileName($pluginPath))), $true)
$latestLogPath = Join-Path $workPath "logs\latest.log"
if ([System.IO.File]::Exists($latestLogPath)) {
    [System.IO.File]::Delete($latestLogPath)
}

$process = [System.Diagnostics.Process]::new()
$process.StartInfo = [System.Diagnostics.ProcessStartInfo]::new()
$process.StartInfo.FileName = $javaPath
$process.StartInfo.Arguments = "-Dfile.encoding=UTF-8 -Xms384M -Xmx1024M -jar `"$serverPath`" nogui"
$process.StartInfo.WorkingDirectory = $workPath
$process.StartInfo.UseShellExecute = $false
$process.StartInfo.CreateNoWindow = $true
$process.StartInfo.RedirectStandardInput = $true
$process.StartInfo.RedirectStandardOutput = $true
$process.StartInfo.RedirectStandardError = $true
$process.StartInfo.StandardOutputEncoding = [System.Text.Encoding]::UTF8
$process.StartInfo.StandardErrorEncoding = [System.Text.Encoding]::UTF8
if (-not $process.Start()) {
    throw "Failed to start the server process."
}
$standardError = $process.StandardError.ReadToEndAsync()

$startupDeadline = [DateTime]::UtcNow.AddSeconds($StartupTimeoutSeconds)
$startupDetected = $false
$startupOutput = [System.Text.StringBuilder]::new()
while (-not $process.HasExited -and [DateTime]::UtcNow -lt $startupDeadline) {
    $read = $process.StandardOutput.ReadLineAsync()
    $remaining = [Math]::Max(1, [int]($startupDeadline - [DateTime]::UtcNow).TotalMilliseconds)
    if (-not $read.Wait($remaining)) {
        break
    }
    $line = $read.Result
    if ($null -eq $line) {
        break
    }
    [void]$startupOutput.AppendLine($line)
    if ($line -match "Done \([0-9.,]+s\)!" -or $line -match 'For help, type "help"') {
        $startupDetected = $true
        break
    }
}

if (-not $startupDetected) {
    if (-not $process.HasExited) {
        $process.Kill()
    }
    $process.WaitForExit()
    $failedLog = $startupOutput.ToString() + "`n" + $standardError.Result
    [System.IO.File]::WriteAllText(
        (Join-Path $workPath "smoke.log"),
        $failedLog,
        [System.Text.Encoding]::UTF8
    )
    throw "Server did not finish starting within $StartupTimeoutSeconds seconds."
}

$commands = @(
    "notice status",
    "notice send &aSmoke test",
    "notice language en",
    "notice reload",
    "notice status",
    "notice language zh-cn",
    "notice status",
    "notice language ja",
    "notice status",
    "notice language fr",
    "notice status",
    "notice language ko",
    "notice status"
)
foreach ($command in $commands) {
    $process.StandardInput.WriteLine($command)
}
$process.StandardInput.WriteLine("stop")
$process.StandardInput.Flush()
$process.StandardInput.Close()
$standardOutput = $process.StandardOutput.ReadToEndAsync()

if (-not $process.WaitForExit($StartupTimeoutSeconds * 1000)) {
    $process.Kill()
    throw "Server did not stop within $StartupTimeoutSeconds seconds."
}
$process.WaitForExit()

$logText = $startupOutput.ToString() + $standardOutput.Result + "`n" + $standardError.Result
# Windows terminal encoding can lose localized messages. The server file is UTF-8.
if ([System.IO.File]::Exists($latestLogPath)) {
    $logText += "`n" + [System.IO.File]::ReadAllText($latestLogPath, [System.Text.Encoding]::UTF8)
}
$logPath = Join-Path $workPath "smoke.log"
[System.IO.File]::WriteAllText($logPath, $logText, [System.Text.Encoding]::UTF8)
$started = $startupDetected -and (
    $logText -match "Done \([0-9.,]+s\)!" -or $logText -match 'For help, type "help"'
)

$decode = {
    param([string]$value)
    [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($value))
}
$required = @(
    "Enabling Notice v$ExpectedVersion",
    "storage=yaml",
    "Configuration reloaded.",
    "Notice $ExpectedVersion status",
    "Disabling Notice v$ExpectedVersion",
    (& $decode "6rO17KeA66W8IOymieyLnCDshqHstpztlojsirXri4jri6Qu"),
    (& $decode "6K+t6KiA5bey5pu05pS55Li6IHpoLWNu44CC"),
    (& $decode "6KiA6Kqe44KSIGphIOOBq+WkieabtOOBl+OBvuOBl+OBn+OAgg=="),
    (& $decode "TGFuZ3VlIGTDqWZpbmllIHN1ciBmci4="),
    (& $decode "bGFuZ3VhZ2Xrpbwga2/roZwg67OA6rK97ZaI7Iq164uI64ukLg==")
)
$missing = @($required | Where-Object { -not $logText.Contains($_) })
$serverIdentityFound = $ExpectedServerPattern.Length -eq 0 -or $logText -match $ExpectedServerPattern
$pluginFailures = @(
    "Could not load 'plugins\Notice-$ExpectedVersion.jar'",
    "Error occurred while enabling Notice",
    "Error occurred while disabling Notice",
    "Could not initialize bStats for Notice",
    "Error occurred while executing command 'notice'",
    "Folia scheduler API was detected but could not be initialized",
    "Could not access the server scheduler API",
    "The server scheduler rejected a task",
    "Command exception: /notice",
    "UnsupportedOperationException: The Bukkit scheduler cannot be used on Folia"
) | Where-Object { $logText.Contains($_) }

$result = [ordered]@{
    started = $started
    exitCode = $process.ExitCode
    serverIdentityFound = $serverIdentityFound
    pluginVersionFound = $logText.Contains("Notice v$ExpectedVersion")
    requiredMessagesMissing = $missing
    pluginFailures = $pluginFailures
    log = $logPath
}
$result | ConvertTo-Json -Depth 4

if ((-not $serverIdentityFound) `
        -or $process.ExitCode -ne 0 `
        -or $missing.Count -gt 0 `
        -or $pluginFailures.Count -gt 0) {
    exit 1
}
