# GitHub Pages 发布说明（az-tools 网页）

本仓库网页在 `web/`，由 `.github/workflows/pages.yml` 发布。  
站点地址：

```text
https://1169789797.github.io/az-tools/
```

免费账号下，**私有仓库不能用 GitHub Pages**。下面三步做完，工作流才能成功。

---

## 1. 确认仓库是 Public

打开仓库 **Settings → General**，拉到最下面 **Danger Zone**。

- 应显示：`This repository is currently public.`
- 若是 private：点 **Change visibility** 改成 **Public**（免费账号必须公开才能用 Pages）

也可用接口核对：公开仓库的 `private` 为 `false`，且之后 `has_pages` 会在开通后变为 `true`。

---

## 2. 在 Settings → Pages 配好发布来源

打开：**Settings → Pages**（Build and deployment）。

本仓库推荐：

| 项 | 选什么 |
| --- | --- |
| **Source** | **GitHub Actions** |
| Branch | 不用管（选 Actions 后不走分支发布） |

说明：

- 页面若写着 `GitHub Pages is currently disabled`，说明还没开通，必须改 Source 并保存。
- **Source** 也可以选 **Deploy from a branch**（选分支 + `/` 或 `/docs`），但本仓库发布目录是 `web/`，根目录和 `docs/` 都不适合当站点根，所以**不要用分支方式**，用 **GitHub Actions**。
- Visibility 里的 Enterprise / 30 天试用与本次无关，不用点。
- 工作流默认令牌**不能**代你建站；这一步必须在网页设置里做一次。

配好后，Pages 设置页通常会出现站点 URL。

---

## 3. 到 Actions 看构建是否成功

1. 打开仓库 **Actions**
2. 找工作流 **Deploy Pages**（文件是 `.github/workflows/pages.yml`）
3. 看最近一次运行是否全部绿勾

触发方式：

- 推送到 `main`，且改动了 `web/` 或 `.github/workflows/pages.yml`
- 或在 Actions 里打开 **Deploy Pages** → **Run workflow** 手动跑

成功标志：

- `Checkout` / `Setup Pages` / `Upload site` / `Deploy` 都通过
- 浏览器打开 `https://1169789797.github.io/az-tools/` 能看到「阿Z混淆」

常见失败：

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| `Get Pages site failed` / `Not Found` | 第 2 步还没选 **GitHub Actions**，`has_pages` 仍为 false | 回到 Settings → Pages 配好再重跑 |
| `Unexpected value 'administration'` | 工作流 YAML 写了不支持的 `permissions` | 不要给默认令牌加 `administration` |
| 私有仓库提示 Upgrade | 免费账号不能给 private 开 Pages | 先改成 Public |

本地预览：直接打开 `web/index.html` 即可。用 `file://` 时页脚 `version.json` 可能读不到，不影响其它功能。
