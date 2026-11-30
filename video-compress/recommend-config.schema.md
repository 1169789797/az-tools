# recommend-config.json 字段说明

人工维护的配置说明（非 JSON Schema 校验器）。

| 字段 | 含义 |
|------|------|
| `ffprobe` / `ffmpeg` | 可执行文件路径，已在 PATH 时写命令名即可 |
| `extensions` | 扫描后缀 |
| `resolutionMetric` | 固定 `maxSide`：用 `max(宽,高)` 分档，兼容竖屏 |
| `skipWhen` | 高效编码 + 低码率 + 长边≤1080 → **skip** |
| `alsoSkipWhen` | 长边≤720 且码率≤阈值 → **skip**（任意编码） |
| `tierRules` | 按 `minMaxSide`/`maxMaxSide` 匹配；可带 `minVideoKbps`/`maxVideoKbps` 细分 |
| `recommendation` | `downscale` / `reencode` / `evaluate` / 匹配后仍可能被 skip 覆盖 |
| `audio.stripInCommandsDefault` | 生成的 ffmpeg 命令是否默认 `-an` |

修改分档或 CRF 后重新运行 `Scan-VideoRecommend.ps1` 即可。