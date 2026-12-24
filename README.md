<div align="center">
  <img src="docs/screenshots/app_icon.png" alt="历史大世界 App Icon" width="112" />
  <h1>历史大世界 · ChronoAtlas</h1>
  <p><strong>穿越五千年人类文明全景星图 · 探索历史上的今天</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20Room%20%2B%20Retrofit-E6BE6C?style=flat-square" alt="Architecture" />
  </p>
</div>

---

## 界面预览 · Visual Showcase

<div align="center">
  <img src="docs/screenshots/app_showcase.png" alt="历史大世界核心界面预览" width="100%" />
</div>

### 馆藏视觉美学 · Museum Art Direction

应用采用 **「玄夜鎏金（Obsidian & Imperial Gold）」** 与 **「宣纸墨韵（Archival Parchment）」** 双主题设计，融合 `Cinzel`、`Playfair Display` 与 `Plus Jakarta Sans` 排印体系，打造博物馆策展级的历史阅读体验。

| 黄金星盘视觉主图 | 远古文明史诗纪元 | 丝路与大航海时代 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/hero_banner.png" alt="黄金星盘主视觉" width="280" /> | <img src="docs/screenshots/era_ancient.png" alt="远古文明插画" width="240" /> | <img src="docs/screenshots/era_voyage.png" alt="丝路与大航海插画" width="240" /> |

---

## 核心功能亮点

### 1. 今日史海 · 历史上的今天（Today in History & Time Machine）
- **实时维基百科史库 + 离线优先架构**：接入 Wikimedia On This Day REST API（中文优先、英文自动容灾），结合 Room 本地索引数据库与馆藏精选史料，首次打开 **0ms 秒开首屏**，断网依然流畅浏览。
- **时空穿越罗盘**：一键滑动切换前后日期、随机穿越全年任意一天，或打开底部「时空穿越罗盘」直达 366 天中任意坐标（内置登月日、晶体管诞生、君士坦丁堡等传奇快捷坐标）。
- **多维筛选与全文检索**：按「全部史料 / 重大事件 / 历史诞辰 / 伟人逝世 / 节庆纪念」实时过滤，支持按事件、人物与年份即时搜索。
- **同时代世界坐标**：点开任意一条历史档案，不仅可阅读详情、分享与跳转完整百科，还能同步俯瞰同一时期全球六大文明所处的王朝与时代。

### 2. 文明星图 · 5000 年全球共时星轨（Civilization Star-Orbit Atlas）
- **自定义 Compose Canvas 动态星盘**：覆盖 **公元前 3000 年 — 公元 2026 年**，将华夏文明、地中海与欧洲、尼罗河与两河、丝路与阿拉伯、南亚印度河、美洲古文明六大文明绘制为动态星轨。
- **实时时空切片滑块**：拖动黄金时间滑块，星盘轨道随物理弹簧平滑旋转，瞬间回答「当秦始皇统一六国时，罗马、埃及、玛雅正在发生什么？」。
- **人类六大史诗纪元深潜**：从「远古曙光」到「星辰大海」，完整呈现纪元里程碑、改变世界的发明与时代巨擘。

### 3. 时空对撞 · 东西方平行历史 & 蝴蝶效应（Parallel Realms）
- **双轨平行对照**：精选公元前 5 世纪至公元 19 世纪多个关键世纪，左右同屏对比「东方脉络」与「西方与世界」，提炼跨洲「文明共振点」。
- **历史蝴蝶效应链**：以可展开的多米诺因果链，揭示 1453 君士坦丁堡陷落、751 怛罗斯之战、1947 晶体管诞生如何一步步改写现代人类生活。

### 4. 史海试炼场 · 交互式历史侦探（Chrono Trivia Arena）
- **谁更早？（Chrono Duel）**：两则真实历史事件同场对决，检验时空直觉，连胜赢取积分与「太史令」等阶称号。
- **年份盲盒（Year Guesser）**：根据历史线索拖动黄金时间轴锁定年份，按误差区间精准计分并解锁深度史实解析。

---

## 丝滑流畅的性能工程设计

| 优化维度 | 实现方案 |
| :--- | :--- |
| **零卡顿重组控制** | 所有领域模型与 `UiState` 均标注 `@Immutable`，搭配 `StateFlow` + `collectAsStateWithLifecycle()` 精准跳过无关重组 |
| **Draw 阶段视差动画** | 顶部头图视差与旋转星盘全部在 `Modifier.graphicsLayer` 与 `Canvas` Draw 阶段执行，滑动全程不触发 Composable 重组 |
| **长列表极致复用** | 所有 `LazyColumn` / `LazyRow` 均配置稳定 `key` 与 `contentType`，确保高刷屏 60/120fps 顺滑滚动 |
| **零反射 JSON 解析** | 采用 Moshi KSP 编译期代码生成（`@JsonClass(generateAdapter = true)`），彻底消除运行时反射开销 |
| **三层高速缓存体系** | OkHttp 15MB 磁盘缓存 + Room 复合索引 `(month, day)` 持久化缓存 + Coil 异步解码与内存/磁盘双缓存 |
| **全形态响应式适配** | `enableEdgeToEdge()` 全面屏沉浸体验，基于 `BoxWithConstraints` 自动在手机 `NavigationBar` 与平板/折叠屏 `NavigationRail` 间切换 |

---

## 项目架构

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # 全面屏壳层、自适应导航与 NavHost 路由图
├── model/
│   └── HistoricalModels.kt          # @Immutable 领域模型定义
├── data/
│   ├── curated/
│   │   ├── CuratedOnThisDayCatalog.kt # 馆藏离线精选史料库
│   │   └── WorldHistoryAtlasData.kt   # 五千年六大文明、纪元、平行时空与试炼题库
│   ├── local/
│   │   ├── CachedEventEntity.kt       # Room 缓存实体（含月/日复合索引）
│   │   ├── HistoricalEventDao.kt      # Flow 响应式 DAO 与事务更新
│   │   └── ChronoDatabase.kt          # Room 单例数据库
│   ├── remote/
│   │   ├── WikimediaApiService.kt     # 维基百科 On This Day REST API 接口
│   │   └── NetworkClient.kt           # OkHttp 磁盘缓存与 Retrofit 工厂
│   └── repository/
│       └── HistoryRepository.kt       # 离线优先统一数据仓库
├── viewmodel/
│   ├── TodayHistoryViewModel.kt       # 今日史海、时空罗盘与实时同步状态
│   ├── AtlasViewModel.kt              # 文明星图、平行时空与蝴蝶效应状态
│   └── TriviaViewModel.kt             # 史海试炼双模式积分引擎
└── ui/
    ├── theme/                         # 玄夜鎏金 & 宣纸墨韵 M3 主题与本地字体
    ├── components/                    # 动态星盘背景、异步画作组件与通用标签
    └── screens/                       # 今日史海、详情、文明星图、纪元深潜、时空对撞、试炼场
```

---

## 快速构建运行

### 环境要求
- Android Studio Ladybug / Meerkat 或更高版本
- JDK 11+
- Android SDK 37（最低兼容 Android 7.0 / API 24）

### 编译指令
```bash
# 克隆仓库
git clone <your-repo-url>
cd ChronoAtlas

# 编译 Debug APK
./gradlew :app:assembleDebug

# 运行单元测试
./gradlew :app:testDebugUnitTest
```

> 无需配置任何第三方 API Key，联网即可自动拉取维基百科实时史料并自动缓存至本地。

---

## License

MIT License
