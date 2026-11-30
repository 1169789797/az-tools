#Requires -Version 5.1
<#
.SYNOPSIS
  扫描文件夹中的视频，用 ffprobe 读取信息并按 recommend-config.json 给出压缩建议。

.EXAMPLE
  .\Scan-VideoRecommend.ps1 -FolderPath "D:\Videos\inbox"

.EXAMPLE
  .\Scan-VideoRecommend.ps1 -FolderPath "D:\Videos" -Recurse -ExportJson ".\reports\scan.json"
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string] $FolderPath,

    [string] $ConfigPath = '',

    [switch] $Recurse,

    [string] $ExportJson,

    [switch] $IncludeCommands
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Read-Config {
    param([string] $Path)
    if (-not (Test-Path -LiteralPath $Path)) {
        throw "找不到配置: $Path"
    }
    return Get-Content -LiteralPath $Path -Raw -Encoding UTF8 | ConvertFrom-Json
}

function Get-ExecutablePath {
    param([string] $Name)
    if ($Name -match '[\\/]') {
        if (-not (Test-Path -LiteralPath $Name)) { throw "找不到: $Name" }
        return $Name
    }
  $cmd = Get-Command $Name -ErrorAction SilentlyContinue
    if (-not $cmd) { throw "未找到 $Name，请安装 FFmpeg 并加入 PATH，或在 recommend-config.json 中写全路径" }
    return $cmd.Source
}

function Parse-Fraction {
    param([string] $Value)
    if ([string]::IsNullOrWhiteSpace($Value)) { return $null }
    if ($Value -match '^(\d+)/(\d+)$') {
        $d = [double]$Matches[2]
        if ($d -eq 0) { return $null }
        return [double]$Matches[1] / $d
    }
    if ($Value -match '^\d+(\.\d+)?$') { return [double]$Value }
    return $null
}

function Get-ProbeJson {
    param([string] $Ffprobe, [string] $File)
    $out = & $Ffprobe -hide_banner -v error -show_format -show_streams -print_format json -i $File 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "ffprobe 失败: $File`n$out"
    }
    return $out | ConvertFrom-Json
}

function Get-VideoStream {
    param($Probe)
    foreach ($s in $Probe.streams) {
        if ($s.codec_type -eq 'video') { return $s }
    }
    return $null
}

function Get-AudioStreams {
    param($Probe)
    @($Probe.streams | Where-Object { $_.codec_type -eq 'audio' })
}

function Get-KbpsFromBitrate {
    param($Bitrate)
    if ($null -eq $Bitrate -or $Bitrate -eq '') { return $null }
    $n = [double]$Bitrate
    if ($n -le 0) { return $null }
    return [math]::Round($n / 1000, 1)
}

function Estimate-Bitrates {
    param($Probe, [string] $FilePath)

    $format = $Probe.format
    $duration = [double]$format.duration
    $sizeBytes = [double]$format.size
    $totalKbps = Get-KbpsFromBitrate $format.bit_rate

    if ($null -eq $totalKbps -and $duration -gt 0 -and $sizeBytes -gt 0) {
        $totalKbps = [math]::Round(($sizeBytes * 8) / $duration / 1000, 1)
    }

    $video = Get-VideoStream $Probe
    $audios = Get-AudioStreams $Probe

    $videoKbps = Get-KbpsFromBitrate $video.bit_rate
    $audioKbpsSum = 0.0
    $audioKnown = $true
    foreach ($a in $audios) {
        $ak = Get-KbpsFromBitrate $a.bit_rate
        if ($null -eq $ak) { $audioKnown = $false; break }
        $audioKbpsSum += $ak
    }

    if ($null -eq $videoKbps -and $null -ne $totalKbps) {
        if ($audioKnown) {
            $videoKbps = [math]::Max(0, $totalKbps - $audioKbpsSum)
        }
        else {
            $videoKbps = $totalKbps
        }
    }

    [PSCustomObject]@{
        DurationSec   = $duration
        SizeMb        = if ($sizeBytes -gt 0) { [math]::Round($sizeBytes / 1MB, 2) } else { $null }
        TotalKbps     = $totalKbps
        VideoKbps     = $videoKbps
        AudioKbps     = if ($audioKnown) { [math]::Round($audioKbpsSum, 1) } else { $null }
        AudioTrackCnt = $audios.Count
    }
}

function Test-TierMatch {
    param($Rule, [double] $MaxSide, [double] $VideoKbps)

    if ($null -ne $Rule.PSObject.Properties['minMaxSide']) {
        if ($MaxSide -lt [double]$Rule.minMaxSide) { return $false }
    }
    if ($null -ne $Rule.PSObject.Properties['maxMaxSide']) {
        if ($MaxSide -gt [double]$Rule.maxMaxSide) { return $false }
    }
    if ($null -ne $Rule.PSObject.Properties['minVideoKbps']) {
        if ($null -eq $VideoKbps -or $VideoKbps -lt [double]$Rule.minVideoKbps) { return $false }
    }
    if ($null -ne $Rule.PSObject.Properties['maxVideoKbps']) {
        if ($null -eq $VideoKbps -or $VideoKbps -gt [double]$Rule.maxVideoKbps) { return $false }
    }
    return $true
}

function Test-ShouldSkip {
    param($Config, [string] $Codec, [double] $MaxSide, $VideoKbps)

    $vc = if ([string]::IsNullOrWhiteSpace($Codec)) { '' } else { $Codec.ToLowerInvariant() }
    $vk = if ($null -ne $VideoKbps) { $VideoKbps } else { [double]::MaxValue }

    $skip = $Config.skipWhen
    $efficient = @($skip.efficientCodecs | ForEach-Object { $_.ToLowerInvariant() })
    if ($efficient -contains $vc) {
        if ($MaxSide -le [double]$skip.maxSideAtOrBelow -and $vk -le [double]$skip.videoKbpsAtOrBelow) {
            return @{ Skip = $true; Reason = $skip.note }
        }
    }

    $also = $Config.alsoSkipWhen
    if ($MaxSide -le [double]$also.maxSideAtOrBelow -and $vk -le [double]$also.videoKbpsAtOrBelow) {
        return @{ Skip = $true; Reason = $also.note }
    }

    return @{ Skip = $false; Reason = '' }
}

function Get-ScaleFilter {
    param([int] $TargetMaxSide, [int] $Width, [int] $Height)

    if ($Width -ge $Height) {
        return "scale=${TargetMaxSide}:-2"
    }
    return "scale=-2:${TargetMaxSide}"
}

function Build-FfmpegCommand {
    param(
        $Config,
        [string] $InputPath,
        [string] $Action,
        [int] $TargetMaxSide,
        [string] $Encoder,
        [int] $Crf,
        [string] $Preset,
        [int] $Width,
        [int] $Height,
        [bool] $StripAudio
    )

    if ($Action -eq 'skip') { return $null }

    $dir = Split-Path -Parent $InputPath
    $base = [System.IO.Path]::GetFileNameWithoutExtension($InputPath)
    $ext = [System.IO.Path]::GetExtension($InputPath)
    $suffix = $Config.suffixOut
    $out = Join-Path $dir ($base + $suffix + $ext)

    $ff = $Config.ffmpeg
    $parts = @(
        "`"$ff`"",
        '-hide_banner', '-y',
        '-i', "`"$InputPath`""
    )

    $vf = @()
    if ($Action -eq 'downscale' -and $TargetMaxSide -gt 0) {
        $curMax = [math]::Max($Width, $Height)
        if ($curMax -gt $TargetMaxSide) {
            $vf += (Get-ScaleFilter -TargetMaxSide $TargetMaxSide -Width $Width -Height $Height)
        }
    }

    if ($vf.Count -gt 0) {
        $parts += '-vf', ($vf -join ',')
    }

    $parts += '-c:v', $Encoder, '-crf', $Crf, '-preset', $Preset

    if ($Config.output.tagHvc1ForApple -and $Encoder -match '265') {
        $parts += '-tag:v', 'hvc1'
    }
    if ($Config.output.movflagsFastStart) {
        $parts += '-movflags', '+faststart'
    }

    if ($StripAudio) {
        $parts += '-an'
    }
    else {
        $parts += '-c:a', $Config.audio.reencodeAudioCodec
        $parts += '-b:a', ('{0}k' -f $Config.audio.reencodeAudioBitrateKbps)
    }

    $parts += "`"$out`""
    return ($parts -join ' ')
}

function Get-Recommendation {
    param($Config, $Probe, [string] $FilePath)

    $video = Get-VideoStream $Probe
    if (-not $video) {
        return [PSCustomObject]@{
            File           = $FilePath
            Verdict        = 'error'
            Action         = 'skip'
            Summary        = '无视频流'
            Reason         = ''
            Width          = 0
            Height         = 0
            MaxSide        = 0
            Codec          = ''
            Fps            = $null
            VideoKbps      = $null
            TotalKbps      = $null
            SizeMb         = $null
            DurationSec    = $null
            TierRuleId     = ''
            TargetMaxSide  = $null
            FfmpegCommand  = $null
        }
    }

    $w = [int]$video.width
    $h = [int]$video.height
    $maxSide = [math]::Max($w, $h)
    $codec = [string]$video.codec_name
    $fps = Parse-Fraction $video.avg_frame_rate
    if ($null -eq $fps) { $fps = Parse-Fraction $video.r_frame_rate }

    $br = Estimate-Bitrates $Probe $FilePath
    $skipTest = Test-ShouldSkip $Config $codec $maxSide $br.VideoKbps
    if ($skipTest.Skip) {
        return [PSCustomObject]@{
            File           = $FilePath
            Verdict        = 'skip'
            Action         = 'skip'
            Summary        = '已足够小 / 高效低码率，建议跳过'
            Reason         = $skipTest.Reason
            Width          = $w
            Height         = $h
            MaxSide        = $maxSide
            Codec          = $codec
            Fps            = $fps
            VideoKbps      = $br.VideoKbps
            TotalKbps      = $br.TotalKbps
            SizeMb         = $br.SizeMb
            DurationSec    = $br.DurationSec
            AudioKbps      = $br.AudioKbps
            AudioTrackCnt  = $br.AudioTrackCnt
            TierRuleId     = ''
            TargetMaxSide  = $null
            FfmpegCommand  = $null
        }
    }

    $matchedRule = $null
    foreach ($rule in $Config.tierRules) {
        if (Test-TierMatch -Rule $rule -MaxSide $maxSide -VideoKbps $br.VideoKbps) {
            $matchedRule = $rule
            break
        }
    }

    if (-not $matchedRule) {
        return [PSCustomObject]@{
            File           = $FilePath
            Verdict        = 'skip'
            Action         = 'skip'
            Summary        = '未命中任何分档规则'
            Reason         = '可在 recommend-config.json 增加 tierRules'
            Width          = $w
            Height         = $h
            MaxSide        = $maxSide
            Codec          = $codec
            Fps            = $fps
            VideoKbps      = $br.VideoKbps
            TotalKbps      = $br.TotalKbps
            SizeMb         = $br.SizeMb
            DurationSec    = $br.DurationSec
            AudioKbps      = $br.AudioKbps
            AudioTrackCnt  = $br.AudioTrackCnt
            TierRuleId     = ''
            TargetMaxSide  = $null
            FfmpegCommand  = $null
        }
    }

    $action = [string]$matchedRule.recommendation
    $verdict = 'recommend'

    if ($action -eq 'evaluate') {
        $high = [double]$Config.highBitrateForReencodeKbps
        if ($null -ne $br.VideoKbps -and $br.VideoKbps -gt $high) {
            $action = 'reencode'
            $matchedRule = [PSCustomObject]@{
                id              = '720-eval-reencode'
                encoder         = 'libx265'
                crf             = 27
                preset          = 'medium'
                targetMaxSide   = $maxSide
                summary         = '≤720p 但码率仍偏高 → 同分辨率重编码'
            }
        }
        else {
            $verdict = 'skip'
            $action = 'skip'
        }
    }

    if ($verdict -eq 'skip' -and $action -eq 'skip') {
        return [PSCustomObject]@{
            File           = $FilePath
            Verdict        = 'skip'
            Action         = 'skip'
            Summary        = $matchedRule.summary
            Reason         = 'evaluate 判定无需再压'
            Width          = $w
            Height         = $h
            MaxSide        = $maxSide
            Codec          = $codec
            Fps            = $fps
            VideoKbps      = $br.VideoKbps
            TotalKbps      = $br.TotalKbps
            SizeMb         = $br.SizeMb
            DurationSec    = $br.DurationSec
            AudioKbps      = $br.AudioKbps
            AudioTrackCnt  = $br.AudioTrackCnt
            TierRuleId     = $matchedRule.id
            TargetMaxSide  = $null
            FfmpegCommand  = $null
        }
    }

    $target = [int]$matchedRule.targetMaxSide
    $encoder = [string]$matchedRule.encoder
    $crf = [int]$matchedRule.crf
    $preset = [string]$matchedRule.preset
    $strip = [bool]$Config.audio.stripInCommandsDefault

    $cmd = $null
    if ($IncludeCommands) {
        $cmd = Build-FfmpegCommand -Config $Config -InputPath $FilePath -Action $action `
            -TargetMaxSide $target -Encoder $encoder -Crf $crf -Preset $preset `
            -Width $w -Height $h -StripAudio $strip
    }

    [PSCustomObject]@{
        File           = $FilePath
        Verdict        = $verdict
        Action         = $action
        Summary        = $matchedRule.summary
        Reason         = ''
        Width          = $w
        Height         = $h
        MaxSide        = $maxSide
        Codec          = $codec
        Fps            = $fps
        VideoKbps      = $br.VideoKbps
        TotalKbps      = $br.TotalKbps
        SizeMb         = $br.SizeMb
        DurationSec    = $br.DurationSec
        AudioKbps      = $br.AudioKbps
        AudioTrackCnt  = $br.AudioTrackCnt
        TierRuleId     = $matchedRule.id
        TargetMaxSide  = $target
        Encoder        = $encoder
        Crf            = $crf
        FfmpegCommand  = $cmd
    }
}

# --- main ---
$scriptDir = $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($scriptDir)) {
    $scriptDir = Split-Path -Parent $PSCommandPath
}
if ([string]::IsNullOrWhiteSpace($ConfigPath)) {
    $ConfigPath = Join-Path $scriptDir 'recommend-config.json'
}

$config = Read-Config $ConfigPath
$ffprobePath = Get-ExecutablePath $config.ffprobe
if (-not (Test-Path -LiteralPath $FolderPath)) {
    throw "文件夹不存在: $FolderPath"
}

$folder = (Resolve-Path -LiteralPath $FolderPath).Path
$useRecurse = $Recurse.IsPresent -or [bool]$config.scanRecurseDefault
$patterns = @($config.extensions | ForEach-Object { '*' + $_ })

$files = @()
foreach ($pat in $patterns) {
    if ($useRecurse) {
        $files += Get-ChildItem -LiteralPath $folder -Filter $pat -File -Recurse -ErrorAction SilentlyContinue
    }
    else {
        $files += Get-ChildItem -LiteralPath $folder -Filter $pat -File -ErrorAction SilentlyContinue
    }
}
$files = $files | Sort-Object FullName -Unique

if ($files.Count -eq 0) {
    Write-Warning "未找到视频: $folder (后缀: $($config.extensions -join ', '))"
    return
}

Write-Host "ffprobe: $ffprobePath"
Write-Host "扫描: $folder ($($files.Count) 个文件, Recurse=$useRecurse)"
Write-Host ''

$results = foreach ($f in $files) {
    try {
        $probe = Get-ProbeJson $ffprobePath $f.FullName
        Get-Recommendation -Config $config -Probe $probe -FilePath $f.FullName
    }
    catch {
        [PSCustomObject]@{
            File      = $f.FullName
            Verdict   = 'error'
            Action    = 'skip'
            Summary   = $_.Exception.Message
            Reason    = ''
            MaxSide   = $null
            VideoKbps = $null
        }
    }
}

$results | Format-Table -AutoSize File, Verdict, Action, MaxSide, Codec, VideoKbps, SizeMb, TierRuleId, TargetMaxSide, Summary

$recommend = @($results | Where-Object { $_.Verdict -eq 'recommend' })
$skipped = @($results | Where-Object { $_.Verdict -eq 'skip' })
Write-Host ''
Write-Host ("建议处理: {0}  |  跳过: {1}  |  错误: {2}" -f $recommend.Count, $skipped.Count, ($results | Where-Object { $_.Verdict -eq 'error' }).Count)

if ($IncludeCommands -and $recommend.Count -gt 0) {
    Write-Host ''
    Write-Host '--- 示例 ffmpeg 命令（未执行，请先抽查一条）---'
    foreach ($r in $recommend) {
        if ($r.FfmpegCommand) {
            Write-Host $r.FfmpegCommand
            Write-Host ''
        }
    }
}

if ($ExportJson) {
    $exportDir = Split-Path -Parent $ExportJson
    if ($exportDir -and -not (Test-Path -LiteralPath $exportDir)) {
        New-Item -ItemType Directory -Path $exportDir -Force | Out-Null
    }
    $payload = [PSCustomObject]@{
        scannedAt  = (Get-Date).ToString('o')
        folder     = $folder
        configPath = (Resolve-Path -LiteralPath $ConfigPath).Path
        items      = $results
    }
    $payload | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath $ExportJson -Encoding UTF8
    Write-Host "已导出: $ExportJson"
}