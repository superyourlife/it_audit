[CmdletBinding()]
param(
    [switch]$SkipPull,
    [switch]$SkipBuild,
    [switch]$SkipDeploy,
    [switch]$Yes,
    [switch]$Help,
    [string]$BuildHost = "root@192.168.60.71",
    [string]$GitUser = "",
    [string]$GitPass = ""
)

$ErrorActionPreference = "Stop"

$usage = @"
用法: powershell -ExecutionPolicy Bypass -File scripts\deploy.ps1 [选项]

  -SkipPull      跳过 git pull
  -SkipBuild     跳过 Maven 构建，复用 target 下已有 jar
  -SkipDeploy    只拉代码 + 构建 + 校验产物
  -Yes           跳过替换 jar 前的确认
  -Help          显示帮助
  -GitUser       HTTP Git 账号（可选）
  -GitPass       HTTP Git 密码（可选）

说明:
  Windows 没有可用 Bash 时使用本包装脚本。它会把 deploy.sh 上传到
  $BuildHost 的 /tmp 下执行，执行完自动删除远程临时脚本。
"@

if ($Help) {
    Write-Output $usage
    exit 0
}

if (($GitUser -and -not $GitPass) -or (-not $GitUser -and $GitPass)) {
    throw "GitUser 和 GitPass 必须同时设置，或同时留空"
}

function ConvertTo-BashSingleQuoted([string]$value) {
    $singleQuote = [string][char]39
    $escaped = $value.Replace($singleQuote, $singleQuote + "\" + $singleQuote + $singleQuote)
    return $singleQuote + $escaped + $singleQuote
}

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$bashScript = Join-Path $scriptDir "deploy.sh"
if (-not (Test-Path -LiteralPath $bashScript)) {
    throw "deploy.sh not found: $bashScript"
}

$remoteScript = "/tmp/koca-authcenter-deploy-" + [guid]::NewGuid().ToString("N") + ".sh"
$bashArgs = @()
if ($SkipPull) { $bashArgs += "--skip-pull" }
if ($SkipBuild) { $bashArgs += "--skip-build" }
if ($SkipDeploy) { $bashArgs += "--skip-deploy" }
if ($Yes) { $bashArgs += "--yes" }
$argLine = $bashArgs -join " "

$exitCode = 0
try {
    & scp -q -o BatchMode=yes -o ConnectTimeout=10 $bashScript "${BuildHost}:$remoteScript"
    if ($LASTEXITCODE -ne 0) {
        throw "scp failed with exit code $LASTEXITCODE"
    }

    $envPrefix = ""
    if ($GitUser) {
        $envPrefix = "GIT_USER=" + (ConvertTo-BashSingleQuoted $GitUser) + " GIT_PASS=" + (ConvertTo-BashSingleQuoted $GitPass) + " "
    }

    $remoteCommand = $envPrefix + "bash '$remoteScript'"
    if ($argLine) {
        $remoteCommand += " $argLine"
    }

    & ssh -o BatchMode=yes -o ConnectTimeout=10 $BuildHost $remoteCommand
    $exitCode = $LASTEXITCODE
}
finally {
    & ssh -o BatchMode=yes -o ConnectTimeout=10 $BuildHost "rm -f '$remoteScript'" 2>$null | Out-Null
}

exit $exitCode