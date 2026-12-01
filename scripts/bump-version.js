/**
 * 发布用：versionCode +1，并同步 app 内嵌网页的 version.json。
 * 仅由 run.sh 调用；run_debug.sh 不调用。
 */
const fs = require('fs');
const path = require('path');

const root = path.join(__dirname, '..');
const versionPath = path.join(root, 'version.json');
const wwwVersionPath = path.join(root, 'app', 'src', 'main', 'assets', 'www', 'version.json');

const raw = fs.readFileSync(versionPath, 'utf8');
const data = JSON.parse(raw);

if (typeof data.version !== 'string' || !data.version.trim()) {
  console.error('version.json 缺少有效字段 version（展示版本，如 "2.0"）');
  process.exit(1);
}

const prevCode = Number(data.versionCode);
if (!Number.isFinite(prevCode) || prevCode < 1) {
  console.error('version.json 的 versionCode 须为正整数');
  process.exit(1);
}

data.versionCode = prevCode + 1;

fs.writeFileSync(versionPath, `${JSON.stringify(data, null, 2)}\n`, 'utf8');

const wwwPayload = {
  versionCode: data.versionCode,
  versionName: data.version,
};
fs.writeFileSync(wwwVersionPath, `${JSON.stringify(wwwPayload)}\n`, 'utf8');

console.log(`版本已递增: ${data.version} (versionCode ${prevCode} → ${data.versionCode})`);