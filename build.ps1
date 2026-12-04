# 一键编译脚本。
# 用工程旁边 .tools 里下好的 JDK 17 和 Gradle 8.5，不依赖系统环境变量。
#
#   .\build.ps1            # 编译并出 jar
#   .\build.ps1 runClient  # 直接启动游戏测试

$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$tools = Join-Path (Split-Path -Parent $projectRoot) '.tools'

$jdk = Get-ChildItem $tools -Directory -Filter 'jdk-17*' | Select-Object -First 1
if (-not $jdk) { throw "找不到 JDK 17，请检查 $tools 目录" }

$gradleBat = Join-Path $tools 'gradle-8.5\bin\gradle.bat'
if (-not (Test-Path $gradleBat)) { throw "找不到 Gradle，请检查 $gradleBat" }

$env:JAVA_HOME = $jdk.FullName
$env:GRADLE_USER_HOME = Join-Path $tools 'gradle-home'
$env:Path = "$($jdk.FullName)\bin;" + $env:Path

Write-Host "JDK   : $($jdk.Name)"
Write-Host "Gradle: 8.5"

$task = if ($args.Count -gt 0) { $args } else { @('build') }
Push-Location $projectRoot
try {
    & $gradleBat @task --console=plain --no-watch-fs
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
