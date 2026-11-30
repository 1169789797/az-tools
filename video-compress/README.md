# video-compress — 批量扫描与压缩建议（Windows）

基于 **ffprobe** 读取每个视频的信息，再按 `recommend-config.json` 给出：

- **4K / 2K** → 建议缩到 **1080p**（H.265 CRF）
- **约 1080p 高码率** → 同分辨率重编码；中等码率 → 可降到 **720p**
- **已是 HEVC/AV1 等且码率已低** → **跳过**
- **长边 ≤720p 且码率不高** → **跳过**

本目录**默认只出建议、不执行转码**。确认后再用生成的 ffmpeg 命令，或后续扩展批处理脚本。

## 前置条件

1. 安装 [FFmpeg](https://www.gyan.dev/ffmpeg/builds/)（Windows 常用 gyan.dev 构建），把 `bin` 加入系统 **PATH**。
2. 或在本机 `recommend-config.json` 里写全路径，例如：
   ```json
   "ffprobe": "C:\\ffmpeg\\bin\\ffprobe.exe",
   "ffmpeg": "C:\\ffmpeg\\bin\\ffmpeg.exe"
   ```

## 用法

在 **PowerShell** 中（建议先 `cd` 到本目录）：

```powershell
# 只扫当前文件夹里的 .mp4 等（默认不递归）
.\Scan-VideoRecommend.ps1 -FolderPath "D:\Videos\inbox"

# 包含子文件夹
.\Scan-VideoRecommend.ps1 -FolderPath "D:\Videos\inbox" -Recurse

# 导出 JSON 报告，并打印建议的 ffmpeg 命令（仍不执行）
.\Scan-VideoRecommend.ps1 -FolderPath "D:\Videos\inbox" -IncludeCommands -ExportJson ".\reports\scan.json"
```

若提示无法运行脚本，在当前窗口执行一次：

```powershell
Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned
```

## 修改规则

编辑 **`recommend-config.json`**：

| 想改什么 | 改哪里 |
|----------|--------|
| 4K/2K 降到 1080 还是 720 | `tierRules` 里 `minMaxSide` / `targetMaxSide` |
| 多高码率算「偏高」 | `highBitrateForReencodeKbps`、`tierRules[].minVideoKbps` |
| 何时一律跳过 | `skipWhen`、`alsoSkipWhen` |
| 默认命令里去掉音轨 | `audio.stripInCommandsDefault`: true |
| 输出文件名后缀 | `suffixOut` |

字段说明见 **`recommend-config.schema.md`**。

## 输出列说明

| 列 | 含义 |
|----|------|
| Verdict | `recommend` = 建议处理；`skip` = 跳过；`error` = 探测失败 |
| Action | `downscale` / `reencode` / `skip` |
| MaxSide | max(宽, 高)，用于分档 |
| TierRuleId | 命中的配置规则 id |

## 与仓库根目录文档

总览与背景见：`../视频压缩技术.md`

## 文件一览

```
video-compress/
  README.md
  recommend-config.json      # 可改推荐策略
  recommend-config.schema.md
  Scan-VideoRecommend.ps1    # 扫描入口
  reports/                   # 可选，放 ExportJson 输出（见 .gitignore）
```

## 后续可扩展（未实现）

- 读取 `scan.json` 批量执行 ffmpeg（需二次确认）
- 去音频专用模式：仅 `-c:v copy -an`