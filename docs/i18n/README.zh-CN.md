# LugTone — 鼓螺丝音高调音器与泛音均衡器

**LugTone** (`com.northfield.lugtone`) 是一款使用 Kotlin、Jetpack Compose 和 Material 3 构建的精密声学鼓皮调音工作台。

## 亮点
- **放射状圆形鼓皮螺丝地图工作台：** 交互式 4/6/8/10/12 螺丝多边形雷达，标绘每个拉杆的实时 Hz、目标环及动画星形交叉扭矩箭头。
- **瞬态选通贝塞尔模式 DSP：** 抛物线插值 FFT + 戈策尔细化，将圆膜 `(0,1)` 中心基音与 `(1,1)` 螺丝边缘音高在用户锁定的频段内剥离，防止拉杆附近的频率跳跃。
- **精密触觉锁定脉冲与应用快捷方式：** 当螺丝锁定在目标的 `±0.5 Hz` 范围内时提供触觉脉冲，并附带军鼓、通鼓、底鼓的快速启动快捷方式及 Jetpack Glance 桌面小部件。
- **鼓组矩阵与音程间距：** 跨军鼓、底鼓和通鼓的击打至共振面 Hz 比例、半音差及全套鼓组音程间距，支持 CSV 与品牌化 PDF 调音卡导出。
- **可选 Pro 功能：** Play Billing v8 (`$3.99/月`, `$24.99/年`, `$49.99` 终身买断）、Firebase AI Logic (`gemini-2.5-flash`) 多模态鼓皮与杂音顾问，以及可选的租户隔离云端 Firestore 鼓组库同步。

## 构建与验证
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## 隐私与许可
- 零广告，零强制登录，零麦克风音频存储。见 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)。
- 采用 [Apache License 2.0](LICENSE) 许可。