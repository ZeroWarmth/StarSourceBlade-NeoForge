# StarSourceBlade — Unofficial NeoForge Port | 星源拔刀剑

**Original mod: wzz · AI-assisted NeoForge port: Zero_warmth**

This authorized, unofficial port brings the 11 blades of [StarSource](https://modrinth.com/mod/starsource) from Forge 1.20.1 to Minecraft 1.21.1. Cast a curved sword formation that converges ahead of you, call down a storm of phantom swords or summon a field of fire. The port adapts the original 1.2fix3 special attacks (SA), models, textures and recipes.

### Installation
- Minecraft **1.21.1** · NeoForge **21.1.228 or later in the 21.1 series** · Java **21**.
- Install **SlashBlade Resharped 2.0.7-1.21.1** separately. The dependency is not bundled.
- Install only one StarSourceBlade JAR. Remove earlier ports and do not install the original Forge file alongside it. Back up existing worlds before updating.

### About this port
I started this project to bring wzz’s blades to a modpack I’m working on. The pack doesn’t have a name yet, but the addon can be played without it. I used AI to help port the code, compare special attacks with the original and prepare the documentation. This disclosure applies to the port, not the original mod.

R4 was tested in single-player on NeoForge 21.1.267. Some attacks spawn over a thousand entities. Test performance before adding it to a large pack. Dedicated servers, shaders and full modpack compatibility have not been verified.

### 中文介绍
**原作：wzz · 非官方移植与维护：Zero_warmth · 本次移植使用了 AI 辅助。**

我最初想让自己正在制作的整合包也能用上这套刀，于是经原作者同意，将[《星源拔刀剑》](https://modrinth.com/mod/starsource)的 Forge 1.20.1 版（1.2fix3）移植到了 NeoForge 1.21.1。整合包暂未定名，大家不需要安装该整合包也能使用这个附属模组。

这套刀各有自己的剑技。蓄力释放「薛定谔的轨迹」，剑阵会在身后单侧展开，朝视线前方约 20 格处汇聚；「霜月」会唤出成片幻影剑；「星火」和「终火」则会展开各自的领域。移植时，我使用 AI 辅助适配代码、对照原版剑技并整理文档。此说明仅针对本次移植，不涉及原作的创作过程。

**安装环境：** Minecraft 1.21.1、NeoForge 21.1.228 或更高的 21.1 系列版本、Java 21。请另行安装**拔刀剑重锋 2.0.7-1.21.1**。更新前请备份存档，移除旧版星源拔刀剑，不要同时安装 Forge 原包。

**测试范围：** R4 已在 NeoForge 21.1.267 的单人世界测试。部分剑技会一次生成上千个实体，建议先在测试存档中确认性能。尚未验证独立服务器、光影和完整整合包兼容性。

### Credits & permissions · 署名与授权

- Original Author / 原作者：[wzz (WoZhiZhan)](https://github.com/WoZhiZhan)
- Original Repository / 原版源码：[Star Source Blade](https://github.com/WoZhiZhan/Star-Source-Blade)
- Original Mod / 原版模组：[StarSource](https://modrinth.com/mod/starsource)
- Original Version / 原版版本：Forge 1.20.1 - 1.2fix3
- NeoForge Port / 移植维护：[Zero_warmth](https://github.com/ZeroWarmth)
- Development / 制作方式：AI-assisted development（AI 辅助制作）
- License / 许可证：All Rights Reserved

### Special Thanks · 特别鸣谢

Special thanks to **wzz (WoZhiZhan)** for creating the original
StarSourceBlade mod and granting permission to port, publish
and publicly share the source code of this unofficial NeoForge version.

This port was originally created for a personal modpack currently
under development, with the aim of preserving the original gameplay
and unique special attacks on newer Minecraft versions.

特别感谢原作者 **wzz（我之战）** 制作了如此优秀的星源拔刀剑，
并授权本项目进行高版本移植、公开发布及公开移植版源码。

本项目最初是为了一个正在制作中的整合包而诞生，
旨在让更多高版本玩家体验原版星源拔刀剑独特的玩法与剑技。

本项目为非官方移植版本，使用 AI 辅助完成移植工作。
原作品版权归原作者及相应权利人所有。

## Build from source · 从源码构建

Use JDK 21. Create `libs/` and place your copy of `SlashBladeResharped-2.0.7-1.21.1.jar` there. This project does not require the Forge original or precompiled StarSourceBlade classes.

请使用 JDK 21，在工程根目录创建 `libs/`，放入上述重锋前置。首次标准构建需要联网获取 Gradle、NeoForge 和开发依赖。无需星源原包、R3 成品或额外的字节码转换工具。

```powershell
# Windows
.\gradlew.bat clean build
```

```sh
# Linux / macOS
sh gradlew clean build
```

Output / 产物：`build/libs/StarSourceBlade-1.2fix3-nf4-mc1.21.1-SB2.0.7.jar`。The `checkPort` task checks the packaged SA classes, recipe count, model references, credits and version. It does not launch Minecraft.

For a preconfigured local development environment, `-PlocalClasspathFile=/absolute/path/to/classpath.txt` skips ModDevGradle and uses an existing, patched NeoForge 21.1.228 compile classpath, one absolute JAR path per line. Keep the dependency in `libs/` as above. This alternative is for compilation and packaging only.

本次构建使用以上离线方式。标准联网方式因依赖仓库连接超时，未完成全流程验证。不要提交本机依赖清单、前置 JAR 或测试存档。

The Java sources include code reconstructed from the authorized original and the R3 port. This is not the original author's development repository. See [credits](CREDITS.md), [license](LICENSE) and [R4 test notes](docs/testing-zh.md).

源码包括从获授权的原版及 R3 移植产物还原、适配的 Java 代码，并非原作者的开发仓库。
