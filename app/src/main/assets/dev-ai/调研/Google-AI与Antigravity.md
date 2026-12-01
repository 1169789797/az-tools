# Google AI 与 Antigravity

采集日期：**2026-12-01**。官方页：[Antigravity 定价](https://antigravity.google/pricing)、[Google AI 计划](https://one.google.com/about/google-ai-plans/)。

## 能不能像 Cursor 一样用？

| 问题 | 答案 |
|------|------|
| 有独立 **AI 编程 IDE** 吗？ | 有 — **Google Antigravity**（Agent 改代码、多任务、浏览器调试等） |
| 能继续用习惯的 VS Code 吗？ | 部分可以：Antigravity **IDE 扩展** + 终端 **Antigravity CLI（`agy`）**；完整体验偏 Antigravity 应用 |
| 就是 Cursor 里换 Gemini 吗？ | **不是同一件事**。Cursor 内可选 Gemini 往往走 **API 单价**；Google 个人订阅主力是 **Antigravity 配额 + Google One AI 档** |

社区反馈里 Gemini 在 **复杂前端 / 框架细节** 上口碑常不错，但**无保证**；建议用你自己的 RN / 兼容性案例做 A/B。

## 个人订阅价档（USD，官网常见标价）

| 套餐 | 约价 / 月 | 写代码相关 |
|------|-----------|------------|
| Antigravity **个人免费** | $0 | 每周刷新配额；偏 Gemini 4 Hydrogen；可体验全流程 |
| **Google AI Plus** | $4.99 | 偏 Gemini 消费者应用，**不是**主力编程套餐 |
| **Google AI Pro** | $19.99 | Antigravity **更高配额**（约 5 小时刷新）；**Gemini 4 Neon** 等；AI Studio 编码；每月约 **$10** Cloud API 抵扣 |
| **Google AI Ultra 5x** | $99.99 | 最高消费档配额；**Gemini 4 Carbon** 等；API 抵扣约 **$40** |
| **Google AI Ultra 20x** | $199.99 | 更高配额；API 抵扣约 **$100** |

年付、地区、家庭组会改变实付；**Workspace 公司账号不能直接用个人 AI Pro/Ultra 买 Antigravity**，需个人 Google 账号或企业 Gemini Enterprise。

## Antigravity vs Gemini CLI（2026 口径）

| | Antigravity | Gemini CLI（`gemini` 仓库） |
|--|-------------|------------------------------|
| 面向谁 | 个人开发者、Pro/Ultra 订阅 | 企业 **Code Assist**、Cloud 许可为主 |
| 免费个人 | 有（周配额） | 个人免费已迁移 Antigravity 方向（见官方 README） |
| 和 Cursor 相似度 | **高**（Agent IDE） | **低**（终端为主） |

## API 按量（不走订阅时）

- **Google AI Studio / Gemini API**：按 token 计费；Pro 订阅附带每月 Cloud **抵扣额度**，API 账户通常需绑定账单（官方说明有最低充值要求，额度用完后再按量）。
- 适合：已有 CI、自研脚本、或想在 **别的编辑器** 里接 Gemini。

## 中国区注意

- 需稳定访问 Google 账号、One 订阅与 Antigravity 下载渠道。
- 支付与地区锁定以 Google 结账页为准。

## 个人下一步

1. 先 **Antigravity 免费** 跑一周，只测 Cursor 搞不定的前端 / RN 题。
2. 明显更好再开 **AI Pro** 一个月，与 Cursor $60 **双持**对比。
3. 结果写回 [Cursor 自用](../自用/Cursor-旧版60美元.md) 的「备注」。

## 相关

- [套餐总览](../对比/套餐总览.md)
- [海外备选](../对比/海外备选.md)