# 开发说明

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

## 开发环境

- Java `21`
- Minecraft `1.21.1`
- NeoForge `21.1.217+`
- Gradle wrapper

常用命令：

```powershell
.\gradlew.bat generateModMetadata
.\gradlew.bat build
.\gradlew.bat runClient
```

## 元数据生成

NeoForge 元数据模板位于：

```text
src/main/templates/META-INF/neoforge.mods.toml
```

构建时会通过 `generateModMetadata` 展开到：

```text
build/generated/sources/modMetadata/META-INF/neoforge.mods.toml
```

其中 `mod_version` 来自 `gradle.properties`，当前为：

```text
1.0.0-1.21.1-Neoforge
```

## 注意事项

- 保持 `mod_version`、README、docs 和 release notes 的版本号一致。
- 不要把旧 Continuity 上游 tag 一次性推送到 NeoCTM 新仓库。
- 如果完整 `build` 在 Windows 本地遇到 `neoforge-21.1.217.jar` 文件锁，先确认是否有 IDE、Gradle daemon 或 Java 进程占用该文件。
