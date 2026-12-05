<#
.SYNOPSIS
    edu-platform 一键构建脚本（后端测试 + 前端打包）。

.DESCRIPTION
    自动定位项目自带的 JDK 26，并把临时目录指向项目内的 .build-tmp，
    避免部分 Windows 环境禁止 Java / Node 写入 %TEMP% 导致构建失败。

.PARAMETER LocalRepo
    把 Maven 本地仓库指向项目内的 .m2repo。首次会从用户目录复制已有依赖。
    当命令行构建报 AccessDeniedException（无法写入 C:\Users\<用户>\.m2）时使用。

.PARAMETER SkipTests
    跳过单元测试，只打包后端。

.PARAMETER BackendOnly
    只构建后端。

.PARAMETER FrontendOnly
    只构建前端。

.EXAMPLE
    .\scripts\build.ps1

.EXAMPLE
    .\scripts\build.ps1 -LocalRepo -SkipTests
#>
param(
    [switch]$LocalRepo,
    [switch]$SkipTests,
    [switch]$BackendOnly,
    [switch]$FrontendOnly
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

if ($BackendOnly -and $FrontendOnly) {
    throw 'BackendOnly 与 FrontendOnly 不能同时使用'
}

# ---------- 1. 定位 JDK ----------
$jdk = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $jdk = $env:JAVA_HOME
}
if (-not $jdk) {
    $bundled = Get-ChildItem -Path (Join-Path $root '..\jdk-26_windows-x64_bin') -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } |
        Select-Object -First 1
    if ($bundled) { $jdk = $bundled.FullName }
}
if (-not $jdk) {
    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCmd) { $jdk = Split-Path -Parent (Split-Path -Parent $javaCmd.Source) }
}
if (-not $jdk) {
    throw '未找到 JDK，请先安装 JDK 26，或设置 JAVA_HOME 环境变量'
}
$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;$env:Path"
Write-Host "[env] JAVA_HOME = $jdk"

# ---------- 2. 临时目录放到项目内 ----------
$tmp = Join-Path $root '.build-tmp'
New-Item -ItemType Directory -Force -Path $tmp | Out-Null
$env:TMP = $tmp
$env:TEMP = $tmp
$env:MAVEN_OPTS = "-Djava.io.tmpdir=$tmp"
Write-Host "[env] TMP = $tmp"

# ---------- 3. 后端 ----------
if (-not $FrontendOnly) {
    $mvnArgs = @('-B')
    if ($LocalRepo) {
        $repo = Join-Path $root '.m2repo'
        $settings = Join-Path $root '.mvn-settings-local.xml'
        $userRepo = Join-Path $env:USERPROFILE '.m2\repository'
        if (-not (Test-Path $repo) -and (Test-Path $userRepo)) {
            Write-Host '[maven] 首次使用项目内仓库，正在复制已有依赖（约 200 MB）...'
            New-Item -ItemType Directory -Force -Path $repo | Out-Null
            robocopy $userRepo $repo /E /NFL /NDL /NJH /NJS /R:1 /W:1 | Out-Null
        }
        New-Item -ItemType Directory -Force -Path $repo | Out-Null
        $repoXml = $repo.Replace('\', '/')
        @"
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.2.0">
  <localRepository>$repoXml</localRepository>
</settings>
"@ | Set-Content -LiteralPath $settings -Encoding utf8NoBOM
        $mvnArgs += @('-s', $settings)
        Write-Host "[maven] 使用项目内仓库: $repo"
    }
    if ($SkipTests) {
        $mvnArgs += @('-DskipTests', 'package')
    } else {
        $mvnArgs += 'test'
    }

    Write-Host '[backend] 开始构建...'
    Push-Location $root
    try {
        & "$root\mvnw.cmd" @mvnArgs
        if ($LASTEXITCODE -ne 0) { throw "后端构建失败，退出码 $LASTEXITCODE" }
    } finally {
        Pop-Location
    }
    Write-Host '[backend] 构建成功'
}

# ---------- 4. 前端 ----------
if (-not $BackendOnly) {
    $web = Join-Path $root 'edu-web'
    Push-Location $web
    try {
        if (-not (Test-Path (Join-Path $web 'node_modules'))) {
            Write-Host '[frontend] 安装依赖...'
            npm install
            if ($LASTEXITCODE -ne 0) { throw "npm install 失败，退出码 $LASTEXITCODE" }
        }
        Write-Host '[frontend] 开始构建...'
        npm run build
        if ($LASTEXITCODE -ne 0) { throw "前端构建失败，退出码 $LASTEXITCODE" }
    } finally {
        Pop-Location
    }
    Write-Host '[frontend] 构建成功，产物在 edu-web\dist'
}

Write-Host ''
Write-Host '全部完成。'
