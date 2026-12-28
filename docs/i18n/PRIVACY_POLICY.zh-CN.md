# 隐私政策 — LugTone

**生效日期：** 2026年12月28日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**软件包 ID：** `com.northfield.lugtone`

## 1. 本地优先声学处理 (零音频录制存储)
当您在放射状鼓皮工作台上开始监听时，LugTone 将专门实时访问您的设备麦克风 (`android.permission.RECORD_AUDIO`)。音频样本严格在设备的易失性内存中通过我们的瞬态选通 FFT 与戈策尔 DSP 引擎进行处理，以计算基音 `(0,1)` 和螺丝边缘 `(1,1)` 频率。**LugTone 绝不录制、存储或上传任何原始麦克风音频。**

## 2. 离线存储
所有的鼓组配置文件、击打与共振面 Hz 目标、螺丝测量数据以及鼓皮张力衰减日志均使用 Android Room 和 DataStore 本地存储在您的设备上。您可以随时导出或删除您的本地数据。

## 3. 可选 Google 登录与云端鼓组库同步 (Pro)
通过 Android Credential Manager 和 Firebase 身份验证 (`fleet-04-maani` 下的租户隔离) 使用 Google 登录是 **100% 可选的**，离线调音完全不需要登录。如果您选择登录并启用云端鼓组库同步，您的用户 ID、显示元数据以及保存的鼓组/鼓腔/漂移记录将存储在您专用的、租户隔离的云端 Firestore 路径(`/users/{uid}/...`) 中。

## 4. 可选 AI 鼓皮与军鼓顾问 (Pro)
当您使用从 Android 照片选择器中选取的照片以及测得的鼓腔 Hz JSON 调用 Pro AI 声学顾问时，该图像和结构化鼓腔调音摘要将通过 HTTPS 安全发送至 Firebase AI Logic (`gemini-2.5-flash`)，其唯一目的是生成调音目标和杂音诊断。绝不会在后台访问照片。

## 5. Google Play 计费
应用内订阅和永久买断 (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) 均由 Google Play Billing 独家处理。Northfield Software LTD 不会收集或存储任何支付卡详细信息。

## 6. 联系方式与删除请求
如需请求删除云端账户或已同步的数据，请发送带有主题 `LugTone Data Deletion` 的邮件至 `maanindersinghsidhu@gmail.com`。