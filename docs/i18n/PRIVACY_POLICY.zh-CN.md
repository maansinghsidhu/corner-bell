# 隐私政策 — CornerBell

**生效日期：** 2026年12月28日  
**发布者：** Northfield Software LTD (Maani Singh)  
**联系邮箱：** `support@northfieldsoftware.co.uk`  
**公司地址：** 89 Queens Head Road, Birmingham, United Kingdom

## 1. 离线优先架构
CornerBell 的回合计时器、黄铜钟声合成、音频压低、马尔可夫组合呼叫以及 Room 训练营日志均**在您的设备上 100% 本地运行**，无需强制注册账号，且不含任何第三方广告追踪器。

## 2. 可选云同步与 AI 教练
- **Google 登录与云端 Firestore（可选）：** 如果您选择通过设置登录，您的自定义回合预设、组合牌组和训练营日志将存储在 Firebase Firestore（`fleet-04-maani`，数据库 `corner-bell`）中与您租户隔离的用户记录（`/users/{uid}/...`）下，仅用于在您的多台设备之间同步数据。
- **Firebase AI 逻辑（可选）：** 当您点击“生成教练计划”时，您的训练提示词将被发送至 Gemini 2.5 Flash 以生成结构化的健身计划。提示词绝不会被出售或用于广告投放。

## 3. 使用的权限
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`：确保屏幕关闭时回合计时器与语音呼叫依然可靠运行。
- `POST_NOTIFICATIONS`：显示锁屏回合控制（暂停、跳过、停止）。

## 4. 数据删除
您随时可以在应用内删除任何本地训练营日志、自定义预设或组合牌组，或登出并通过发送电子邮件至 `support@northfieldsoftware.co.uk` 请求彻底删除账号数据。
