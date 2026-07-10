# 资源包兼容

NeoCTM 面向 OptiFine 风格资源包和 Continuity 扩展规格提供原生 NeoForge 支持。

## 支持格式

| 格式 | 用途 |
|------|------|
| OptiFine connected textures | 方块连接纹理 |
| OptiFine emissive textures | 方块与物品模型发光纹理 |
| OptiFine custom block layers | 自定义方块渲染层 |
| Continuity specifications | Continuity 扩展规格 |

参考：

- [Continuity specification wiki](https://github.com/PepperCode1/Continuity/wiki)

## 内置资源包

NeoCTM 包含以下内置资源包：

| 资源包 | 用途 |
|--------|------|
| NeoCTM - Default Connected Textures | 默认连接纹理 |
| NeoCTM - Glass Pane Culling Fix | 玻璃板面剔除修正 |
| NeoCTM - Connected Glass: All Colors | 跨颜色连接玻璃 |

这些资源包可以在 Minecraft 的资源包界面中启用或关闭。

## 兼容边界

- NeoCTM 不提供 OptiFine 本体功能，只处理连接纹理、发光纹理和自定义方块渲染层相关资源。
- NeoCTM 不依赖 Connector 或 Forgified Fabric API。
- 若资源包使用了 OptiFine 的其他独立功能，仍可能需要额外兼容处理。

## 已检查的资源包场景

### Yuushya Release 0.20.0

已检查 `[1.19-1.21] Yuushya Release 0.20.0` 中与 Continuity 相关的特殊纹理需求：

- `optifine/ctm` 下的 `ctm_compact`、`overlay`、`random`、`repeat`、`vertical` 属于 NeoCTM 支持范围。
- `optifine/emissive.properties` 中的 `suffix.emissive=_hilight` 属于 NeoCTM 支持范围。
- `matchTiles` / `connectTiles` 中的 `namespace:optifine/ctm/...` 链式 CTM 贴图引用会按 atlas sprite id 直接匹配。
- `optifine/cit`、`optifine/cem`、`optifine/anim` 不属于 NeoCTM 支持范围。
