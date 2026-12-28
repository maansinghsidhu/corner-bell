# CornerBell — 音乐安全、拳击、泰拳与MMA组合计时器

**CornerBell** (`com.northfield.cornerbell`) 是一款采用 Kotlin、Jetpack Compose、Material 3、Room、DataStore 和 Glance 构建 Darkroom Studio Android 间歇控制台。

## 核心功能
- **音乐安全音频焦点压低 (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**：在播放黄铜圆环钟声、10秒木板击打提示、节拍铃声和语音组合呼叫时，平滑压低 Spotify 等音乐音量，不会静音或导致音乐崩溃。
- **拳套友好放射状圆环画布**：带有节拍同步铃声弧线的同心遥测表盘、实时马尔可夫链打击提词器滚动条以及全屏触控拳套控件。
- **回合时间轴矩阵**：针对拳击、泰拳、MMA、重沙袋和空击预设的自定义回合构建器。
- **AI 格斗训练营教练 (`gemini-2.5-flash`)**：从实战笔记中生成结构化回合计时器和站姿加权组合牌组（带有离线确定性降级方案）。
- **训练营日志与状态报告**：离线 Room 历史记录、CSV 导出（公式安全）、JSON 备份/恢复以及教练级状态评估 PDF 报告。
- **原生 Android 超能力**：带锁屏媒体通知控制的前台服务、快速设置图块、应用快捷方式及 Glance 桌面小组件。

## 从源码构建
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## 隐私与许可
- 零广告，零第三方广告追踪器，100% 离线核心计时器。
- 遵循 Apache-2.0 许可 — Northfield Software LTD (`support@northfieldsoftware.co.uk`)。
