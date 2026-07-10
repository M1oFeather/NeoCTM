# 构建与发布

## 本地构建

Windows：

```powershell
.\gradlew.bat build
```

Linux 或 macOS：

```bash
./gradlew build
```

构建产物位于：

```text
build/libs/
```

推荐发布文件：

```text
neoctm-1.0.0-1.21.1-Neoforge.jar
```

## 版本号

`gradle.properties` 中的 `mod_version` 使用完整发布版本号：

```text
1.0.0-1.21.1-Neoforge
```

`build.gradle` 直接使用 `mod_version` 作为 Gradle project version，不再额外拼接 Minecraft 版本和加载器后缀。

## GitHub Actions

仓库包含两个主要 workflow：

| Workflow | 触发方式 | 用途 |
|----------|----------|------|
| `build.yml` | push / pull request | 构建项目并上传 `build/libs/*.jar` |
| `release.yml` | 推送 `v*` tag | 构建项目并创建 GitHub Release |

## 发布首个版本

首发 tag：

```text
v1.0.0
```

发布命令：

```powershell
git tag v1.0.0
git push origin v1.0.0
```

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

## GitHub Pages 文档

仓库包含 MkDocs 文档配置和 Pages workflow。启用方式：

1. 打开 GitHub 仓库的 Settings。
2. 进入 Pages。
3. Source 选择 GitHub Actions。
4. 推送到 `main` 或 `master`。

workflow 会执行：

```bash
mkdocs build --strict
```

如果仓库已经在 Settings -> Pages 中选择 GitHub Actions 作为 Source，workflow 会将生成的 `site/` 发布到 GitHub Pages。未启用 Pages 时，workflow 只构建文档并跳过部署。
