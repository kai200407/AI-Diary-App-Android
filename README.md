# 📔 AI Diary - 智能日记 App

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge&logo=android" alt="Platform"/>
  <img src="https://img.shields.io/badge/Kotlin-1.9+-purple?style=for-the-badge&logo=kotlin" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material3-blue?style=for-the-badge&logo=jetpackcompose" alt="Compose"/>
  <img src="https://img.shields.io/badge/Architecture-Clean-orange?style=for-the-badge" alt="Architecture"/>
</p>

> 🎙️ **用语音记录碎片想法，让 AI 帮你整理成完整日记**

一款基于 AI 的 Android 智能日记应用，灵感来源于 iOS 快捷指令工作流。通过语音或文字记录日常碎片想法，AI 自动整理成结构化日记，并提取待办事项、分析情绪。

---

## ✨ 功能特性

### 🎤 智能记录
- **语音/文本双模式**：随时切换，想说就说，想写就写
- **碎片想法**：无需完整句子，记录当下灵感
- **时间戳显示**：每条想法自动标记时间

### 🤖 AI 整理
- **一键生成日记**：AI 将碎片想法整理成结构化日记
- **待办事项提取**：自动识别并生成 To-Do 列表
- **情绪分析**：分析日记情绪并打分
- **多模型支持**：支持 OpenAI、DeepSeek、通义千问、Moonshot、智谱、Ollama

### 📊 数据管理
- **历史回溯**：查看任意日期的想法记录
- **全文搜索**：快速查找日记内容
- **批量导出**：支持 Markdown / 纯文本格式
- **数据备份**：JSON 格式备份与恢复

### 🎨 个性化
- **自定义提示词**：定制 AI 生成风格
- **主题切换**：深色/浅色模式
- **多语言**：中文/英文

### 🔒 隐私安全
- **敏感词检测**：自动识别银行卡、身份证等敏感信息
- **本地存储**：数据存储在本地，隐私可控

---

## 🏗️ 技术架构

采用 **Clean Architecture** 分层设计：

```
com.example.journal
├── data                    # 数据层
│   ├── local/database      # Room 数据库
│   ├── local/preferences   # SharedPreferences
│   └── repository          # 仓库实现
├── domain                  # 领域层
│   ├── model               # 业务模型
│   └── usecase             # 用例
├── presentation            # 表现层
│   ├── screen              # 页面 Composable
│   ├── viewmodel           # ViewModel
│   └── component           # 可复用组件
├── service                 # 后台服务
└── util                    # 工具类
```

### 技术栈
| 类别 | 技术 |
|------|------|
| **语言** | Kotlin |
| **UI** | Jetpack Compose (Material 3) |
| **架构** | MVVM + Clean Architecture |
| **数据库** | Room + Flow |
| **异步** | Kotlin Coroutines |
| **导航** | Navigation Compose |
| **语音** | Android SpeechRecognizer |

---

## 📱 截图

> *截图待添加*

---

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17+
- Android SDK 34
- Kotlin 1.9+

### 构建步骤

1. **克隆仓库**
   ```bash
   git clone https://github.com/yourusername/ai-diary-android.git
   cd ai-diary-android
   ```

2. **配置 API Key**
   
   在 `SettingsScreen` 中配置你的 LLM API Key（支持多家服务商）

3. **构建运行**
   ```bash
   ./gradlew assembleDebug
   ```
   或在 Android Studio 中直接运行

---

## 📖 使用指南

### 1️⃣ 记录想法
- 点击主页的 **麦克风按钮** 开始语音输入
- 或切换到 **文本模式** 手动输入
- 碎片想法会自动保存并显示时间戳

### 2️⃣ 生成日记
- 点击 **"生成今日日记"** 按钮
- AI 会整理所有碎片想法，生成结构化日记
- 同时提取待办事项和分析情绪

### 3️⃣ 管理日记
- 在 **日记列表** 查看历史日记
- 使用 **搜索栏** 快速查找
- 点击 **导出按钮** 批量导出

### 4️⃣ 个性设置
- 在 **设置页面** 选择 AI 模型
- 自定义提示词模板
- 设置每日提醒时间

---

## 🤝 贡献

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 发起 Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

---

## 🙏 致谢

- 灵感来源：[YouTube 视频 - iOS 快捷指令日记工作流](https://www.youtube.com/watch?v=ZRv0Z-M7NqM)
- 开发协助：Google Antigravity (Claude Opus)
- UI 设计：Material Design 3

---

<p align="center">
  <b>用 AI 记录生活，让日记变得简单 ❤️</b>
</p>
