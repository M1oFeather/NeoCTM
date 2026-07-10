<p align="center">
  <img src="src/main/resources/assets/neoctm/icon-flat.png" alt="NeoCTM Logo" width="160"/>
</p>

<h1 align="center">NeoCTM</h1>

<p align="center">
  <em>面向 Minecraft 1.21.1 / NeoForge 的原生连接纹理与发光纹理支持</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1-brightgreen?style=flat-square" alt="Minecraft 1.21.1">
  <img src="https://img.shields.io/badge/NeoForge-21.1.217-blue?style=flat-square" alt="NeoForge 21.1.217">
  <img src="https://img.shields.io/badge/Java-21-orange?style=flat-square" alt="Java 21">
  <img src="https://img.shields.io/badge/Version-1.0.0--1.21.1--Neoforge-purple?style=flat-square" alt="Version 1.0.0-1.21.1-Neoforge">
  <img src="https://img.shields.io/badge/License-LGPL--3.0--only-red?style=flat-square" alt="License LGPL-3.0-only">
</p>

---

## 简介

**NeoCTM** 是一个面向 Minecraft `1.21.1` / NeoForge `21.1.x` 的客户端纹理增强模组。它让使用 OptiFine 风格连接纹理、发光纹理和自定义方块渲染层的资源包，可以在原生 NeoForge 环境中工作，而不需要安装 OptiFine。

本项目是 [PepperCode1/Continuity](https://github.com/PepperCode1/Continuity) 的修改版衍生项目，使用 `LGPL-3.0-only` 许可证。当前仓库维护的是独立的 NeoForge 原生发布线。

> NeoCTM 不依赖 Connector 或 Forgified Fabric API。

---

## 前置依赖

| 依赖 | 说明 |
|------|------|
| **Minecraft 1.21.1** | 游戏本体 |
| **NeoForge 21.1.217+** | Mod 加载器 |
| **Java 21** | 运行环境 |

NeoCTM 是客户端模组，服务器不需要安装。

---

## 核心特性

### 连接纹理

- **OptiFine CTM 格式支持** - 读取资源包中的 OptiFine 风格连接纹理配置。
- **Continuity 规格兼容** - 面向 Continuity 连接纹理规格进行适配。
- **原生 NeoForge 渲染路径** - 使用 NeoForge 客户端模型与资源加载能力实现，不走 Fabric 兼容层。

### 发光纹理

- **方块模型发光纹理** - 支持资源包为方块模型提供 emissive 纹理。
- **物品模型发光纹理** - 支持物品模型的发光纹理处理。
- **资源重载集成** - 在资源包切换或重载后重新收集并应用相关纹理。

### 自定义方块渲染层

- **OptiFine custom block layers 格式支持** - 允许资源包指定方块渲染层。
- **透明材质适配** - 为玻璃等透明材质提供更接近 OptiFine / Continuity 的表现。

### 内置资源包

- **NeoCTM - Default Connected Textures** - 默认连接纹理资源包。
- **NeoCTM - Glass Pane Culling Fix** - 玻璃板面剔除修正资源包。
- **NeoCTM - Connected Glass: All Colors** - 跨颜色连接玻璃资源包。

---

## 安装指南

1. 安装 Minecraft `1.21.1` 和 NeoForge `21.1.217` 或更新版本。
2. 从 GitHub Releases 下载 NeoCTM 发布 jar。
3. 将 jar 放入客户端的 `mods` 文件夹。
4. 启动游戏，在资源包界面按需启用 NeoCTM 内置资源包。

推荐下载文件：

```text
neoctm-1.0.0-1.21.1-Neoforge.jar
```

---

## 资源包兼容

NeoCTM 面向以下资源包格式：

| 格式 | 用途 |
|------|------|
| OptiFine connected textures | 方块连接纹理 |
| OptiFine emissive textures | 方块与物品模型发光纹理 |
| OptiFine custom block layers | 自定义方块渲染层 |
| Continuity specifications | Continuity 扩展规格 |

参考文档：

- [Continuity specification wiki](https://github.com/PepperCode1/Continuity/wiki)

### 已检查的资源包场景

- 支持 `matchTiles` / `connectTiles` 中引用 `namespace:optifine/ctm/...` 的链式 CTM 贴图，用于 Yuushya 等资源包里 overlay 规则匹配其他 CTM 生成贴图的场景。
- 已按 `[1.19-1.21] Yuushya Release 0.20.0` 检查其 Continuity 侧特殊纹理需求；其中 CTM、overlay、random、repeat、vertical 和 emissive suffix 属于 NeoCTM 支持范围。
- `optifine/cit`、`optifine/cem`、`optifine/anim` 等 OptiFine 独立功能不属于 Continuity / NeoCTM 范畴。

---

## 构建环境

```bash
# JDK 21
# Gradle 通过 gradlew 自动管理

./gradlew build
```

Windows：

```powershell
.\gradlew.bat build
```

构建产物输出到：

```text
build/libs/
```

---

## 文档站

项目根目录包含 MkDocs 配置，中文文档位于 `docs/`。本地预览：

```powershell
python -m pip install mkdocs
python -m mkdocs serve
```

推送到 GitHub 后，可在仓库 Pages 设置中选择 GitHub Actions，由 `.github/workflows/docs.yml` 自动发布文档网页。

---

## 版本与发布

NeoCTM 的 NeoForge 原生移植版从新的版本线开始。首个公开发布版本为：

```text
1.0.0-1.21.1-Neoforge
```

发布 tag 只使用项目版本号，并添加 `v` 前缀；Minecraft / loader 后缀由 workflow 从 `gradle.properties` 自动读取：

```text
v1.0.0
```

首发发布命令：

```powershell
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions 流程：

| Workflow | 触发方式 | 用途 |
|----------|----------|------|
| `build.yml` | push / pull request | 构建项目并上传 `build/libs/*.jar` |
| `release.yml` | 推送 `v*` tag | 构建项目并创建 GitHub Release |

如果存在对应的发布说明文件：

```text
.github/release-notes/v1.0.0.md
```

发布 workflow 会使用它作为 GitHub Release 正文；否则使用默认说明。

推荐首发提交信息：

```text
docs: prepare NeoCTM 1.0.0 release
```

推荐首发提交流程：

```powershell
git add README.md docs mkdocs.yml .github/workflows .github/release-notes gradle.properties build.gradle src/main/templates/META-INF/neoforge.mods.toml src/main/resources/assets/neoctm/icon.png src/main/resources/assets/neoctm/icon-flat.png
git commit -m "docs: prepare NeoCTM 1.0.0 release"
git push origin main
git tag v1.0.0
git push origin v1.0.0
```

---

## 项目结构

```text
src/main/java/com/miofeather/neoctm/
├── api/                         # 公开 API：CTM 加载器、处理器、发光纹理 API
├── client/                      # 客户端入口、配置界面、模型包装与渲染处理
│   ├── config/                  # NeoCTM 客户端配置与配置界面
│   ├── model/                   # CTM / emissive baked model 包装
│   ├── processor/               # 连接纹理、简单纹理、overlay 等 quad 处理器
│   ├── properties/              # OptiFine / Continuity properties 解析
│   ├── render/                  # Quad / mesh / material 抽象
│   ├── resource/                # 资源加载、贴图收集、模型包装事件
│   └── util/                    # 贴图、方向、随机索引和渲染辅助工具
└── impl/                        # API 的内部实现

src/main/resources/
├── assets/neoctm/               # 图标、语言文件和客户端资源
├── resourcepacks/default/       # 默认连接纹理资源包
├── resourcepacks/glass_pane_culling_fix/
└── resourcepacks/connected_glass_all_colors/
```

---

## 开发说明

- 项目使用 Java `21`。
- NeoForge 元数据由 `src/main/templates/META-INF/neoforge.mods.toml` 生成。
- `gradle.properties` 中的 `mod_version` 是完整发布版本号。
- `build.gradle` 直接使用 `mod_version` 作为 Gradle project version，避免重复拼接 Minecraft / loader 后缀。
- 本仓库保留原 Continuity 的历史来源信息，但 NeoForge 发布线应以 NeoCTM 自己的 tag 和 release 为准。

---

## 作者与致谢

<table>
  <tr>
    <td align="center"><b>维护</b></td>
    <td>MioFeather</td>
  </tr>
  <tr>
    <td align="center"><b>原项目</b></td>
    <td>PepperCode1 / Continuity</td>
  </tr>
  <tr>
    <td align="center"><b>规格参考</b></td>
    <td>Continuity connected textures / emissive textures / custom block layers specifications</td>
  </tr>
  <tr>
    <td align="center"><b>许可证</b></td>
    <td>LGPL-3.0-only</td>
  </tr>
</table>

---

<p align="center">
  <sub>如需排查资源包兼容问题，请优先确认资源包格式、Minecraft 版本、NeoForge 版本和已启用的内置资源包。</sub>
</p>
