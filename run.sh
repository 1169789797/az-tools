#!/usr/bin/env bash
# 打发布向调试包前自动 versionCode +1（改根目录 version.json）。日常开发请用 run_debug.sh。
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v node >/dev/null 2>&1; then
  echo "run.sh 需要 Node.js 以递增 versionCode（请安装 node 或使用 Git Bash + node）" >&2
  exit 1
fi

node scripts/bump-version.js
./gradlew assembleDebug
# ./gradlew assembleRelease
# ./gradlew installDebug
# ./gradlew installRelease