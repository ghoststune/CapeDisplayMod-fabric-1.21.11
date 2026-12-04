# CapeDisplay

纯客户端 Fabric 模组：把玩家的披风显示出来（Mojang 官方披风 / LittleSkin 等 Banner 皮肤站披风），
不装 CSL、不改服务端、不动皮肤系统，直接复用原版披风渲染管线。

## 支持的版本

| 目录 | Minecraft | Java | Fabric Loader | Fabric API |
|---|---|---|---|---|
| [`1.21.11-Fabric/`](1.21.11-Fabric/) | 1.21.11 | 21 | ≥ 0.15 | 0.141.6+1.21.11 |
| [`26.1-Fabric/`](26.1-Fabric/) | 26.1 | 25 | ≥ 0.20.1 | 0.145.1+26.1 |
| [`26.1.1-Fabric/`](26.1.1-Fabric/) | 26.1.1 | 25 | ≥ 0.20.1 | 0.145.4+26.1.1 |
| [`26.1.2-Fabric/`](26.1.2-Fabric/) | 26.1.2 | 25 | ≥ 0.20.1 | 0.155.3+26.1.2 |
| [`26.2-Fabric/`](26.2-Fabric/) | 26.2 | 25 | ≥ 0.20.1 | 0.161.0+26.2 |

**每个版本是独立工程**（不要混用）。26.x 起 Minecraft 不再发布混淆映射，工程改用官方类名、
无 mappings 配置，构建需要 JDK 25 + Gradle 9.8。

## 目录结构

```
.
├── 1.21.11-Fabric/         完整工程（gradlew + src + LICENSE + 该版本 README）
├── 26.1-Fabric/
├── 26.1.1-Fabric/
├── 26.1.2-Fabric/
├── 26.2-Fabric/
├── docs/                   设计与排查文档
│   ├── 技术文档.md                    架构、数据流、Mixin 注入点、构建配置、坑表
│   ├── 使用说明.md                    面向玩家的安装与命令说明
│   ├── 披风穿模问题-排查结论.md        与 FA+Player 资源包叠加时的穿模归因
│   └── 方案A-禁用FA披风修复穿模.md     用 EMF 配置修穿模的操作教程
└── icon/                   Modrinth / 仓库用头像
    ├── icon-512.png
    └── icon-256.png
```

## 它是怎么工作的

按 `sources` 顺序查询，命中就显示：

1. **Mojang 官方披风** —— `api.mojang.com` 拿 UUID → `sessionserver.mojang.com` 解 Base64 纹理属性里的 `textures.CAPE.url`
2. **LittleSkin / 任意 Blessing Skin 站点** —— `<root><用户名>.json` 取 `cape` 字段，纹理在 `<root>textures/<cape>`
3. **手动 override** —— 配置 `overrides`：玩家名 → PNG 直链
4. 都没有 → 不干预，保留原版行为

命中后通过 Mixin 把 `SkinTextures.cape` 换成我们注册的纹理，**模型、摆动动画、鞘翅姿态、
披风可见性设置全部复用原版**，模组本身不画披风。

披风图**任意尺寸都能用**：64×32 直接用；2:1 大图（如 1280×640）最近邻缩放到 64×32；
非 2:1 的图居中裁出最大 2:1 区域再缩放。

## 构建

```bash
cd 1.21.11-Fabric        # 或 26.1-Fabric / 26.2-Fabric …
./gradlew build          # 产物在 build/libs/capedisplay-0.1.1.jar
```

需要 JDK 21（1.21.11）或 JDK 25（26.x）。`gradle.properties` 里的
`org.gradle.java.home` 默认已注释掉，Gradle 会自动找本机 JDK；有多个 JDK 时再手动指定。

## 使用

1. 把对应版本的 `capedisplay-0.1.1.jar` 丢进 `.minecraft/mods/`
2. 装对应版本的 Fabric API
3. 客户端 only；多人服只影响你自己的画面

游戏内命令：

```
/capedisplay help                     # 命令一览
/capedisplay status                   # 开关、来源顺序、每个玩家的查询状态
/capedisplay reload                   # 重载配置并清缓存
/capedisplay clear                    # 清空缓存
/capedisplay debug                    # 切换 debug 日志
/capedisplay test <玩家> [PNG直链]     # 强制指定某个玩家的披风
```

配置在 `config/capedisplay.json`（首次启动自动生成），`debugThirdPerson` /
`debugAutoConnect` / `debugScreenshot` / `debugAutoQuit` 是自动化验收专用开关，正常游玩不需要。

## 已知限制

- 进世界到披风出现有 1–3 秒延迟（异步查询 + 下载），之后走磁盘缓存。
- 只做披风，不做皮肤（SKIN）替换。
- 玩家自己在皮肤设置里关掉披风时，模组不会强显。
- 离线服里玩家名如果和正版/皮肤站用户名对不上，Mojang 查不到，只能用 `overrides` 手动指定。
- 离线服「优先 Mojang」会按名字借到同名的正版玩家披风；只想要皮肤站披风就把 `sources` 设成 `["littleskin"]`。

## 许可

MIT，见各版本目录下的 `LICENSE`。
