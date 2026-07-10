# NeoCTM

NeoCTM 是一个面向 Minecraft `1.21.1` / NeoForge `21.1.x` 的客户端纹理增强模组。它让使用 OptiFine 风格连接纹理、发光纹理和自定义方块渲染层的资源包，可以在原生 NeoForge 环境中工作，而不需要安装 OptiFine。

本项目是 [PepperCode1/Continuity](https://github.com/PepperCode1/Continuity) 的修改版衍生项目，使用 `LGPL-3.0-only` 许可证。当前仓库维护的是独立的 NeoForge 原生发布线。

## 运行需求

| 依赖 | 说明 |
|------|------|
| Minecraft `1.21.1` | 游戏本体 |
| NeoForge `21.1.217+` | Mod 加载器 |
| Java `21` | 运行环境 |

NeoCTM 是客户端模组，服务器不需要安装。

## 核心特性

- 支持 OptiFine connected textures 格式。
- 支持 OptiFine emissive textures 格式。
- 支持 OptiFine custom block layers 格式。
- 兼容 Continuity 连接纹理、发光纹理和自定义方块渲染层规格。
- 支持 `matchTiles` / `connectTiles` 中引用 `namespace:optifine/ctm/...` 的链式 CTM 贴图。
- 包含默认连接纹理、玻璃板剔除修正、跨颜色连接玻璃等内置资源包。
- 不依赖 OptiFine、Connector 或 Forgified Fabric API。

## 当前发布线

首个 NeoForge 原生发布版本：

```text
1.0.0-1.21.1-Neoforge
```

对应 tag：

```text
v1.0.0
```
