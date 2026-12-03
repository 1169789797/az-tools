# 阿Z工具

手机上的名字是「阿Z工具」。内置九个工具模块；**默认工具箱展示六个**：每日要闻、图片处理、肉鸽攻略、热门剧场、数码硬件、公众号拉图。**默认隐藏**（管理员模式才显示）：每日养生、共产主义, 共同富裕、编码 AI。「聊天模拟」代码仍在，工具箱入口暂时隐藏（见 `Tools.kt`）。在「关于我们」里 **3 秒内连点「版本号」5 次** 可开关管理员模式（状态写入本机偏好）。以后加功能时，在 `app/src/main/java/com/qyan/aznews/toolbox/Tools.kt` 里加一条，再在 `MainActivity` 里接上打开方式；若需默认隐藏，把 id 加入 `Toolbox.hiddenUnlessAdmin`。工具箱底部「关于我们」可查看版本号、构建类型与构建时间（打包时写入 `BuildConfig.BUILD_TIME`）。

**App 版本**：单一来源为仓库根目录 [`version.json`](version.json)（`version` 展示名、`versionCode` 内部递增号）。`app/build.gradle.kts` 打包时读取该文件。跑 [`run.sh`](run.sh) 打安装包前会自动 `versionCode + 1` 并同步 `app/src/main/assets/www/version.json`；[`run_debug.sh`](run_debug.sh) / 日常 `installDebug` **不会**改版本。大版本请手改 `version`（如 `2.0` → `2.1`），小构建号交给 `run.sh`。

网页版图片处理在 `web/`（混淆 `index.html`、压缩 `compress.html`），用 GitHub Actions 发布，不打进安装包。App 内为 `app/src/main/assets/www/`（须与 `web/` 同步 `index.html`、`compress.html`、`vendor/`、`version.json`），两份互不自动覆盖。App 里混淆与压缩各用一个 WebView，顶栏切换不整页跳转（`AndroidBridge.switchImageTool`）；浏览器仍走 `index.html` ↔ `compress.html` 链接。

在项目根目录执行。Windows 用 `gradlew.bat`，不要依赖系统里有没有装 Gradle。

需要 JDK 17，以及 `local.properties` 里的 Android SDK 路径（Android Studio 打开工程时会自动写上）。

## 每日要闻的板块顺序

生成图上从上到下就是这个顺序。要调整，改 `app/src/main/java/com/qyan/aznews/section/SectionRegistry.kt` 里 `all` 的先后。

1. 每日要闻（`news`，60s API）
2. 每日金价（`gold`）
3. 汇率（`fx`）
4. 离岸·美指（`fx_macro`：离岸人民币 + 美元指数）
5. 港美指数（`global_index`）
6. 主流币（`crypto`：币安公开行情 `data-api.binance.vision`，USDT×汇率折人民币）
7. 油价（`oil`）
8. 股票（`stock`：A 股）
9. 期货主力（`futures`：螺纹、沪金）
10. 国债·LPR（`bond`）
11. 天气（`weather`）
12. 空气质量（`aqi`）
13. 节假日（`holiday`，内置国务院日程 2025～2027，无需联网）
14. 热门剧场（`theater`，当月片单：电视剧 / 番剧 / 短视频 / 沙雕动画 / 电影 / 综艺，本地维护，无需联网）

新装默认勾选的仍是每日要闻、每日金价、汇率、天气；新增板块默认关闭，生成页自行勾选。

## 手动要闻

在「每日要闻」板块可点 **手动编辑**：每行一条正文，可选「今日一句」。保存后当天生成图片**优先用手动内容**，不依赖接口；点 **清除今天的手动要闻** 可恢复走接口或本地缓存。也可 **从今日接口缓存填入** 再改。

## 聊天模拟（暂未开放）

实现仍在工程里，工具箱入口已隐藏。恢复时在 `Tools.kt` 取消对应注释即可。编辑单聊消息（对方 / 我、可选时间条），用 Canvas 生成 QQ 风格假截图。与腾讯 QQ 无关，仅供娱乐演示。

## 每日养生

工具箱里的「每日养生」。按当前月份取广东、广西的应季蔬菜和水果，并附「广东人的早餐」清单（含今日可点轮换），生成一张可以保存和分享的图。图上会标「广东 · 广西」。其他地区先不做。

四季食材在 `app/src/main/java/com/qyan/aznews/wellness/SeasonalProduce.kt`；早餐清单在 `GuangdongBreakfast.kt`。以后加别的养生小模块，在 `WellnessPoster` 里往海报上再追加一块。

## 热门剧场

工具箱里的「热门剧场」。按月份整理电视剧、动漫番剧、短视频、沙雕动画、电影、综艺等片单，每类 3～5 条；可勾选分类后生成分享图，也可在「每日要闻」里勾选板块 `theater` 画进资讯图。

片单数据在 `app/src/main/java/com/qyan/aznews/theater/TheaterCatalog.kt`：在 `months` 里追加新的 `MonthPack(YearMonth.of(年, 月), …)` 即可换新月份；没有当月条目时会自动用最近一期。

## 肉鸽攻略

工具箱里的「肉鸽攻略」。覆盖七个集成战略主题：灰蕈、傀影、水月、银凇、萨卡兹、界园、黑流树海（当前）。入口有「主题对照」（序号 / 官方名 / 俗称 / 特色机制）；再进主题详情看机制、干员与结局攻略。对照底稿见 `docs/ArkNight/肉鸽主题列表.png`。

数据在 `app/src/main/java/com/qyan/aznews/rogue/`：模型与注册表是 `Models.kt`、`Themes.kt`；各主题正文在 `rogue/content/*.kt`。补某主题内容只改对应文件；给某结局补攻略时，把该结局的 `guide` 从 `null` 换成 `EndingGuide(...)` 即可，一般不用改 UI。切换「当前主题」时改对应主题的 `isCurrent`。

## 数码硬件

工具箱里的「数码硬件」。把原先独立仓库 **az-pc** 的硬件调研笔记迁进 App：DIY 台式机、平板、芯片与 SoC、手机。分类列表 → 文档列表 → Markdown 阅读（表格可横向滑动）；文内相对链接可在已登记文档间跳转。

- 正文：`app/src/main/assets/hardware/`（从 az-pc 同步的 `.md`）
- 目录索引：`app/src/main/java/com/qyan/aznews/hardware/Catalog.kt`
- 界面：`ui/HardwareScreen.kt`；渲染：`hardware/MarkdownHtml.kt`

以后在 az-pc 里改完笔记，把对应 Markdown 拷回 `assets/hardware/`，并在 `Catalog.kt` 补上新文档条目即可。

## 编码 AI

工具箱里的「编码 AI」。记录编程 AI **自用订阅**、**海内外套餐对比**（含国产月卡与约 $30 额度选型）与单产品调研。交互与数码硬件相同：分类 → 文档列表 → Markdown 阅读（表格可横滑）。

- 正文：`app/src/main/assets/dev-ai/`
- 目录索引：`app/src/main/java/com/qyan/aznews/devai/Catalog.kt`
- 界面：`ui/DevAiScreen.kt`

增删文章时同步改 `devai/Catalog.kt` 里的文档条目即可。

## 公众号拉图

工具箱里的「公众号拉图」。粘贴文章链接（可多行）→ **抓取预览** → 勾选要留的图 → **保存选中**。相册路径为 `Pictures/阿Z工具/公众号/yyyy-MM-dd/`（按上海时区当天日期分文件夹）。逻辑来自 `algorithm/node/公众号Doro表情页面/getDoroEmoji.js`，App 内 Kotlin + OkHttp，不增加大型原生依赖。

- 解析：`app/src/main/java/com/qyan/aznews/wechat/WeChatArticleImageParser.kt`（`src` + `data-src`）
- 抓取：`wechat/WeChatImageGrabber.kt`
- 界面：`ui/WeChatGrabScreen.kt`

## 网页（阿Z混淆）

浏览器里打开的是 `web/index.html`（图片混淆）。同目录 `web/compress.html`（阿Z图片压缩）是图片压缩和改尺寸：默认缩小到 50%，也可指定宽度；压缩可选 PNG 减色、JPEG 或 WebP。图片只在本地处理。页脚版本读同目录的 `web/version.json`（当前 `1.2.0` / `3`），和 App 的 `versionName` 不是同一个数。

算法说明在 `docs/obfuscate/小番茄算法.md`。PNG 减色用 `web/vendor/UPNG.js`（依赖同目录的 `pako.min.js`）。

发布目录只有 `web/`：`index.html`、`compress.html`、`ico.png`、`version.json`、`vendor/UPNG.js`、`vendor/pako.min.js`。相对路径按站点根目录解析，所以图标、版本和 `vendor/` 必须跟页面放在一起。仓库根目录是 Android 工程，`docs/` 里还有攻略文档，都不能当成网页根。

推到 `main` 且改了 `web/` 或本工作流时，`.github/workflows/pages.yml` 把 `web/` 原样上传为 Pages 制品再发布。没有打包步骤。

首次开通按这三步（详情见 [docs/github-pages.md](docs/github-pages.md)）：

1. 确认仓库是 **Public**（Settings → General → Danger Zone）
2. **Settings → Pages**：Source 选 **GitHub Actions**（本仓库不要用 Deploy from a branch）
3. 到 **Actions → Deploy Pages** 看构建是否成功

发布地址：`https://1169789797.github.io/az-tools/`

本地看页面：直接打开 `web/index.html`。用 `file://` 时页脚版本可能读不到，不影响其它功能。

## 打一个新的安装包

需要**顺便把内部版本号加一**时（自己装机、发别人测试包），在项目根用 Git Bash 跑：

```bash
./run.sh
```

会先递增 `version.json` 里的 `versionCode`，再 `assembleDebug`。频繁开发调试请用 `run_debug.sh` 或下面的 `gradlew`，不会动版本号。

日常用调试包，可以直接装到手机：

```bat
.\gradlew.bat assembleDebug
```

包在：

```text
app\build\outputs\apk\debug\azTool-debug.apk
```

手机已打开 USB 调试并连上电脑时，打完并装上：

```bat
.\gradlew.bat installDebug
```

只装已经打好的包：

```bat
adb install -r app\build\outputs\apk\debug\azTool-debug.apk
```

vivo 如果提示安装被拒绝，先在开发者选项里打开「USB调试（安全设置）」或「USB安装」。

## 其他常用命令

```bat
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleRelease
```

`testDebugUnitTest` 跑本地单元测试。

`assembleRelease` 打出的是未签名包 `app\build\outputs\apk\release\azTool-release-unsigned.apk`，不能直接安装。要发给别人用，需要自己的签名证书。平时装机用上面的 debug 包即可。

## 清理构建缓存

先停掉 Gradle 后台进程，再删文件。在项目根目录执行。

只清这个工程，下次构建会慢一点，依赖不用重新下载：

```powershell
.\gradlew.bat --stop
.\gradlew.bat clean
Remove-Item -Recurse -Force .gradle, build, app\build -ErrorAction SilentlyContinue
```

`clean` 删的是各模块的 `build`。后面的 `Remove-Item` 再去掉工程里的 `.gradle`（任务记录、配置缓存）。

本机 Gradle 缓存变大时再用下面这条。`caches` 里有已下载的依赖和编译缓存，删掉后第一次构建要重新下载，会比较久：

```powershell
.\gradlew.bat --stop
Remove-Item -Recurse -Force "$env:USERPROFILE\.gradle\caches" -ErrorAction SilentlyContinue
```

不要删 `%USERPROFILE%\.gradle\wrapper`，那里是 Gradle 发行包，删了还得再下一份。Android SDK 在 `D:\Android\Sdk`，也不要当缓存清掉。

手机上这个应用的运行数据（包括已保存的要闻历史）是另一回事，需要时再执行：

```bat
adb shell pm clear com.qyan.aznews
```


顶区标题可在「每日要闻」→「顶区标题」自定义，留空则用「阿Z早报」（最多 24 字，写入本机偏好）。

顶区可在「顶区版式」里切换两种方案（生成图与预览一致）：

```text
报刊条（Band）/ 三栏报头（Calendar）
  首行三栏：左、右各两行（行距一致）；中为「── 标题 ──」。报刊条左为「中文上/英文下」，三栏报头为「英文上/中文下」
```

实现见 `PosterRenderer.kt` 的 `drawHeaderBand` / `drawHeaderCalendar`。

顶区与下方要闻正文间距：海报内 `gap(28f)`（约 28px）。

每日要闻配色按星期轮换（当前为 `schemeMorandi`；周四「疯狂星期四」大红、周六粉红等，见同文件）；方案 A/B 仍保留。定义在 `app/src/main/java/com/qyan/aznews/poster/PosterPalette.kt`。生成图用当天配色；在「生成设置」里可点「预览一周配色」查看七套示例图。
```