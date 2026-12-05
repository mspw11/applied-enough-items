# 交接清单：Applied Enough Items 1.21.1 移植

> 给接手这次移植的人（或 AI 会话）看。读完这份 + `PROJECT-BRIEF.md`，应该能在不翻聊天记录的情况下直接开工。
>
> 最后更新：2026-11-27

---

## 0. 一句话交接

调研和计划已全部完成，**一行代码都还没写**。下一步是从 M0（工程骨架）开始，目标是把 `applied-enough-items` 这个 1.20.1 Forge 模组移植到 1.21.1 NeoForge。

---

## 1. 当前状态

| 项 | 状态 | 说明 |
|---|---|---|
| 上游代码拉取 | 完成 | `applied-enough-items/`，main，commit `2a7543e` |
| 架构分析 | 完成 | 结论见 `PROJECT-BRIEF.md` 与 `PORTING-PLAN-1.21.1.md` |
| 目标版本 API 核对 | 完成 | 已拉 AE2 1.21.1、JEI 1.21.1 源码逐条核对，见本文第 7 节 |
| 环境体检 | 完成 | 见第 3 节 |
| 移植计划 | 完成 | M0–M4，见 `PROJECT-BRIEF.md` 第八节 |
| 工程骨架 | **未开始** | 下一步 |
| 代码迁移 | **未开始** | |
| 打包测试 | **未开始** | |

---

## 2. 文件索引（迁移时全部带走）

| 路径 | 作用 | 体积 |
|---|---|---|
| `PORTING-PLAN-1.21.1.md` | 逐文件改动清单、Mixin 处置方案、风险登记 | 15 KB |
| `PROJECT-BRIEF.md` | 项目情况、需求、已定决策、未决问题、里程碑 | 8 KB |
| `HANDOFF.md` | 本文件 | 10 KB |
| `applied-enough-items/` | 上游项目完整克隆（含 `.git`） | 366 KB |
| `_ref/ae2-1211/` | AE2 1.21.1 分支源码（稀疏克隆，供对照） | 3.9 MB |
| `_ref/jei-1211/` | JEI 1.21.1 分支源码（已展开 Gui/Common/Library 等） | 9.9 MB |

`_ref` 下两个目录是 git 稀疏克隆，**迁移后可直接用**，不需要重新下载。如果丢失，重建命令：

```bash
git clone --depth 1 --filter=blob:none --sparse -b 1.21.1 https://github.com/AppliedEnergistics/Applied-Energistics-2.git ae2-1211
git clone --depth 1 --filter=blob:none -b 1.21.1 https://github.com/mezz/JustEnoughItems.git jei-1211
```

> 注意：`raw.githubusercontent.com` 和 `github.com` 的 git 协议在本机都正常，但 `raw.githubusercontent.com` 的 HTTP 访问被污染，需要走代理。

---

## 3. 环境体检结果（2026-11-27 实测）

| 项目 | 实测结果 | 结论 |
|---|---|---|
| JDK 21 | Zulu `21.0.11`，`JAVA_HOME=D:\Scoop\apps\zulu21-jdk\current` | 可用 |
| PATH 里的 `java` | 指向 Oracle JRE **1.8**（`java8path` 排在 PATH 最前） | 不影响 `gradlew`（优先用 `JAVA_HOME`）；**不要用全局 `gradle` 命令** |
| 内存 | 32 GB | 充足 |
| 磁盘 | C 剩 93.6 GB / D 剩 201 GB / E 剩 203.5 GB | 充足 |
| Git | 2.55.0.windows.3 | 可用 |
| 本机代理 | `127.0.0.1:7890` 在监听，实测可拉 `maven.neoforged.net` | **必须用**，见第 8 节 |
| IDE | 只有 VS Code（`C:\Program Files\Microsoft VS Code`），无 IDEA | 用户待装 IntelliJ IDEA 社区版 |
| 游戏启动器 | PCL / PCLCE，`.minecraft/versions` 为空 | 最终测试时再装 1.21.1 实例 |
| 杀毒 | 卡巴斯基标准版 | 建议加目录排除 |
| 目标项目路径 | 约定 `E:/mcmods/applied-enough-items-1.21.1` | 避开中文路径 |

---

## 4. 迁移注意事项

1. 用户会把**整个工作区**从 `E:/Documents/WorkBuddy/开发区` 迁到新的英文路径（如 `E:/WorkBuddy/mcmod`）。迁移后本文档里的旧路径引用要相应更新。
2. 新项目目录建议独立于工作区，即 `E:/mcmods/applied-enough-items-1.21.1`，不要嵌套在 WorkBuddy 工作区里——WorkBuddy 的 `.workbuddy/` 目录会被 Git 忽略规则干扰，且工作区路径可能带中文。
3. `_ref/` 里的两个仓库不要提交进新项目，它们是只读参考。
4. 上游 `applied-enough-items/` 保留原样（含 `.git`），方便对比原始实现和查看提交历史。

---

## 5. 用户还需要做的三件事

| # | 事项 | 状态 |
|---|---|---|
| 1 | 安装 IntelliJ IDEA 社区版（免费） | 待办 |
| 2 | 确认项目路径（建议 `E:/mcmods/applied-enough-items-1.21.1`） | 待确认 |
| 3 | 卡巴斯基排除 `E:/mcmods` 和 `C:\Users\Administrator\.gradle` | 建议 |

第 3 项不做也能跑，只是首次构建可能从 20 分钟变成 1 小时。

---

## 6. 下一步：M0 逐条动作

目标：一个能编译、能启动、日志里有模组加载记录的空模组。

### 6.1 目录结构

```
applied-enough-items-1.21.1/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/wrapper/{gradle-wrapper.jar, gradle-wrapper.properties}
└── src/main/
    ├── java/github/aqumpusaxy/appliedenoughitems/
    │   ├── AppliedEnoughItems.java
    │   └── config/{ClientConfig.java, CustomSortOrder.java}
    └── resources/
        ├── META-INF/neoforge.mods.toml
        ├── appliedenoughitems.mixins.json
        ├── pack.mcmeta
        └── assets/appliedenoughitems/lang/{en_us.json, zh_cn.json}
```

### 6.2 wrapper 不要重新生成

本机没有全局 `gradle` 命令，**直接从上游项目复制**：

```bash
cp -r applied-enough-items/gradle applied-enough-items/gradlew applied-enough-items/gradlew.bat <新项目>/
```

然后只改 `gradle/wrapper/gradle-wrapper.properties` 里的 `distributionUrl`：

```
distributionUrl=https\://services.gradle.org/distributions/gradle-8.10.2-bin.zip
```

### 6.3 `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=true
org.gradle.parallel=true

# maven.neoforged.net 被 DNS 污染，必须走本机代理；国内可直连的源排除在外
systemProp.http.proxyHost=127.0.0.1
systemProp.http.proxyPort=7890
systemProp.https.proxyHost=127.0.0.1
systemProp.https.proxyPort=7890
systemProp.http.nonProxyHosts=localhost|127.0.0.1|*.modmaven.dev|*.blamejared.com|*.mojang.com|*.minecraft.net|*.gradle.org
systemProp.https.nonProxyHosts=localhost|127.0.0.1|*.modmaven.dev|*.blamejared.com|*.mojang.com|*.minecraft.net|*.gradle.org

minecraft_version=1.21.1
neoforge_version=21.1.169
mod_id=appliedenoughitems
mod_version=2.0.0
ae2_version=19.2.0-beta
jei_version=19.76.1.482
guideme_version=21.1.1
```

> 改完代理配置必须 `./gradlew --stop` 再构建，daemon 会缓存旧的 system property。

### 6.4 `settings.gradle`

```groovy
pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

rootProject.name = 'appliedenoughitems'
```

`plugins.gradle.org` 实测直连 200，不需要额外仓库。

### 6.5 `build.gradle`

```groovy
plugins {
    id 'java'
    id 'net.neoforged.moddev' version '2.0.74'
}

version = mod_version
group = 'github.aqumpusaxy.appliedenoughitems'
base { archivesName = mod_id }

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

neoForge {
    version = neoforge_version

    parchment {
        minecraftVersion = '1.21'
        mappingsVersion = '2024.07.07'
    }

    runs {
        client { client() }
        server { server() }
    }

    mods {
        appliedenoughitems {
            sourceSet sourceSets.main
        }
    }
}

repositories {
    maven { url = 'https://modmaven.dev/' }
    maven { url = 'https://maven.blamejared.com' }
    mavenCentral()
}

dependencies {
    compileOnly "appeng:appliedenergistics2:${ae2_version}"
    compileOnly "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
    compileOnly "org.appliedenergistics:guideme:${guideme_version}"

    runtimeOnly "appeng:appliedenergistics2:${ae2_version}"
    runtimeOnly "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
    runtimeOnly "org.appliedenergistics:guideme:${guideme_version}"
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}
```

> `parchment` 块如果报 DSL 错误，直接删掉，只影响参数名不影响编译。

### 6.6 `src/main/resources/META-INF/neoforge.mods.toml`

```toml
modLoader = "javafml"
loaderVersion = "[4,)"
license = "GNU LGPL 3.0"

[[mods]]
modId = "appliedenoughitems"
version = "2.0.0"
displayName = "Applied Enough Items"
authors = "AqumpusAXY and JasmineRain"
description = '''Add JEI sort order to AE2 terminals.'''
displayTest = "IGNORE_ALL_VERSION"

[[mixins]]
config = "appliedenoughitems.mixins.json"

[[dependencies.appliedenoughitems]]
modId = "neoforge"
type = "required"
versionRange = "[21.1.169,)"
ordering = "NONE"
side = "BOTH"

[[dependencies.appliedenoughitems]]
modId = "minecraft"
type = "required"
versionRange = "[1.21.1,1.22)"
ordering = "NONE"
side = "BOTH"

[[dependencies.appliedenoughitems]]
modId = "ae2"
type = "required"
versionRange = "[19.2.0,)"
ordering = "AFTER"
side = "BOTH"

[[dependencies.appliedenoughitems]]
modId = "jei"
type = "required"
versionRange = "[19.76.1,)"
ordering = "NONE"
side = "CLIENT"
```

### 6.7 `appliedenoughitems.mixins.json`

M0 阶段先留空数组，等 M1 再往里加：

```json
{
  "required": true,
  "minVersion": "0.8",
  "package": "github.aqumpusaxy.appliedenoughitems.mixin",
  "compatibilityLevel": "JAVA_21",
  "mixins": [],
  "client": [],
  "injectors": { "defaultRequire": 1 }
}
```

注意：**没有 `refmap` 字段**，这是刻意的（见 D3）。

### 6.8 `pack.mcmeta`

```json
{
  "pack": {
    "description": "appliedenoughitems resources",
    "pack_format": 34
  }
}
```

### 6.9 主类（M0 版本）

```java
package github.aqumpusaxy.appliedenoughitems;

import github.aqumpusaxy.appliedenoughitems.config.ClientConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(AppliedEnoughItems.MODID)
public class AppliedEnoughItems {
    public static final String MODID = "appliedenoughitems";

    public AppliedEnoughItems(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}
```

`ClientConfig` 的 `ForgeConfigSpec` 改 `net.neoforged.neoforge.common.ModConfigSpec`，其余结构不变。

### 6.10 M0 验收命令

```bash
./gradlew build          # 首次 15–40 分钟
./gradlew runClient      # 进主菜单即算通过
```

日志检查点：出现 `appliedenoughitems` 的加载记录；没有 `Mixin apply failed`；没有 `NoSuchMethodError`。

---

## 7. 已核实的技术事实（勿重复调研）

以下全部通过直接阅读 AE2 `1.21.1` 分支、JEI `1.21.1` 分支源码确认，可直接采信。

### 7.1 AE2 1.21.1（`appeng:appliedenergistics2:19.2.0-beta`）

| 类 / 成员 | 事实 |
|---|---|
| `appeng.client.gui.me.common.KeySorters` | **package-private** `final class`；字段 `public static final Comparator<AEKey> NAME_ASC / NAME_DESC / MOD_ASC / MOD_DESC`；`public static Comparator<AEKey> getComparator(SortOrder, SortDir)` |
| `appeng.client.gui.me.common.Repo` | `public class`；`public static final AMOUNT_ASC / AMOUNT_DESC`；`public final void updateView()`；`getComparator(SortOrder, SortDir)` 与 `getKeyComparator(SortOrder, SortDir)` 都是 **private**；构造 `Repo(IScrollSource, ISortSource)` |
| `Repo.updateView()` 排序位置 | `this.view.sort(getComparator(sortOrder, sortDir))`，且只在 `!isPaused()` 时执行 |
| `Repo` 的 pinned 行 | 1.21.1 新增 `pinnedRow`，用 `PINNED_ROW_COMPARATOR` 单独排序，与 `view` 完全独立 |
| `appeng.client.gui.me.common.MEStorageScreen` | `private final TerminalStyle style`；`protected final Repo repo`；`private SettingToggleButton<SortOrder> sortByToggle`；构造 `(C, Inventory, Component, ScreenStyle)`；按钮用 `addToLeftToolbar(...)` 添加 |
| `MEStorageScreen` 第 801 行 | `if (this.sortByToggle != null) this.sortByToggle.set(getSortBy());`，配置同步时只更新这个字段，不影响我们替换进 `buttons` 列表的按钮 |
| `appeng.client.gui.AEBaseScreen` | `private final VerticalButtonBar verticalToolbar`；`protected final <B extends Button> B addToLeftToolbar(B)`；`public boolean isHandlingRightClick()` |
| `appeng.client.gui.widgets.VerticalButtonBar` | `private final List<Button> buttons` |
| `appeng.client.gui.widgets.IconButton` | `public abstract class IconButton extends Button implements ITooltip`；`protected abstract Icon getIcon()`；1.21.1 的 `renderWidget` 使用 `TOOLBAR_BUTTON_BACKGROUND_HOVER / _FOCUS` 三态 + `zOffset` 分层 |
| `appeng.client.gui.style.Blitter` | `texture(ResourceLocation, int, int)`、`src(x,y,w,h)`、`dest(x,y)`、`opacity(float)`、`colorArgb(int)`、`zOffset(int)`、`blit(GuiGraphics)` 全部存在 |
| `appeng.client.gui.Icon` | `SORT_BY_NAME(0,64)`、`SORT_BY_AMOUNT(16,64)`、`SORT_BY_MOD(96,64)`、`TOOLBAR_BUTTON_BACKGROUND(176,128,18,20)` 及 HOVER/FOCUS 变体 |
| `appeng.core.localization.LocalizationEnum` | `getEnglishText()`、`getTranslationKey()`、`text()`，与 1.20.1 一致 |
| `AEKey` / `AEItemKey` / `AEFluidKey` | `getModId()`、`AEItemKey.of(ItemStack)`、`getItem()`、`AEFluidKey.of(FluidStack)`、`getFluid()` 全部存在 |
| `appeng.client.gui.me.common.PinnedKeys` | `public static void pinKey(AEKey, PinReason)`，`MAX_PINNED = 9`，纯客户端静态集合 |

### 7.2 JEI 1.21.1（`19.76.1.482`）

| 类 / 成员 | 事实 |
|---|---|
| `mezz.jei.gui.startup.JeiGuiStarter.start` | 签名已变为 `(IRuntimeRegistration, JeiGuiSortingConfigData)`，**只有两个参数**，局部变量表与 1.20.1 完全不同 → 原 `locals` 捕获方案必然失效 |
| `mezz.jei.gui.overlay.bookmarks.history.LookupHistory` | `implements IIngredientGridSource`；内部 `private final List<IBookmark> elements`；`public void add(IBookmark)`；`public @Unmodifiable List<IElement<?>> getElements()`；`public void addSourceListChangedListener(SourceListChangedListener)` |
| `LookupHistory` 构造中的初始化 | 直接 `elements.addAll(loaded)`，**不走 `add()`**，所以 mixin `add` 不会误伤磁盘恢复路径 |
| `mezz.jei.gui.bookmarks.IBookmark` | `getType()`、`getElement()`（返回 `IElement<?>`）、`isVisible()`、`setVisible()` |
| `mezz.jei.gui.overlay.elements.IElement<T>` | `getTypedIngredient()` 返回 `ITypedIngredient<T>`，与旧版一致 |
| `mezz.jei.api.ingredients.IIngredientType` | `getIngredientClass()` 仍在；另有更安全的 `castIngredient(Object)` / `getCastIngredient(Object)` |
| 创造标签页遍历方式 | JEI 自己用 `registryAccess.lookupOrThrow(Registries.CREATIVE_MODE_TAB).listElements()`，并调 `tab.buildContents(params)` —— 说明该方法在 1.21.1 **仍是 public** |

### 7.3 NeoForge 1.21.1

| 项 | 事实 |
|---|---|
| 配置 | `net.neoforged.neoforge.common.ModConfigSpec`；`ModContainer.registerConfig(ModConfig.Type.CLIENT, SPEC)` |
| 事件订阅 | `net.neoforged.fml.common.EventBusSubscriber`，写法 `@EventBusSubscriber(modid = MODID, value = Dist.CLIENT)` |
| 玩家登录事件 | `net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn` |
| Mixin 声明 | `neoforge.mods.toml` 里 `[[mixins]] config = "..."`，支持 `requiredMods` / `behaviorVersion` |
| FML 版本 | `loaderVersion = "[4,)"` |
| 依赖字段 | `type = "required"`（不是旧版的 `mandatory = true`） |
| 构建插件 | ModDevGradle `2.0.74`，Groovy 写法 `neoForge { version = "..."; mods { modid { sourceSet sourceSets.main } } }` |

### 7.4 网络（实测）

| 域名 | 直连 | 备注 |
|---|---|---|
| `maven.neoforged.net` | **不通** | DNS 被污染，解析到 `192.133.77.197`（Facebook 段），必须走代理 |
| `plugins.gradle.org` | 200 | 直连可用 |
| `services.gradle.org` | 307 | 直连可用 |
| `modmaven.dev`（AE2） | 200 | 直连可用 |
| `maven.blamejared.com`（JEI） | 200 | 直连可用 |
| `piston-meta.mojang.com` | 200 | 直连可用 |
| `raw.githubusercontent.com` | 不通 | 需要代理 |

---

## 8. 踩坑清单

| # | 坑 | 现象 | 处理 |
|---|---|---|---|
| 1 | `maven.neoforged.net` DNS 污染 | 构建卡在 `Could not resolve net.neoforged:neoforge:21.1.169`，或 `Connection timed out` | gradle.properties 里配 7890 代理（6.3 已给） |
| 2 | 代理配置不生效 | 改了 properties 还是连不上 | Gradle daemon 缓存了 JVM 参数，`./gradlew --stop` 后重试 |
| 3 | PATH 里的 java 是 1.8 | 手动 `gradle build` 报 `Unsupported class file major version` | 只用 `./gradlew`，不要用全局 `gradle`；IDEA 里把 Gradle JVM 设为 Zulu 21 |
| 4 | 中文路径 | NeoForm 反编译阶段报找不到文件 / 乱码 | 项目放纯英文路径（已约定 `E:/mcmods/...`） |
| 5 | 卡巴斯基实时扫描 | 首次构建超过 1 小时 | 排除项目目录和 `~/.gradle` |
| 6 | 首次构建耗时 | 看起来像卡死 20–40 分钟 | 正常。任务栏能看到 `neoForm` / `decompile` 在跑就不要中断；中断后可能残留损坏缓存，需要删 `~/.gradle/caches/modules-2` 重来 |
| 7 | AE2 版本漂移 | mixin 报 `target method not found` | `gradle.properties` 锁死 `19.2.0-beta`；升级前先核对第 7.1 节 |
| 8 | `RepoManager` 单例 | 切换终端/退出重进后，历史更新刷不到新 Repo | M3 阶段改成 `WeakReference` 或按当前 screen 取 Repo |
| 9 | 自定义按钮渲染错位 | 图标偏移 1–2 px 或背景叠两层 | 1.21.1 的 `IconButton` 自带 `yOffset` 和 hover 背景，别重复画；照 7.1 里的三态结构来 |
| 10 | `KeySorters` 不可见 | 编译期报 `KeySorters is not public` | 不要直接 import，用 `@Mixin(targets = "...")` 字符串形式；本项目已决定删除这个 mixin，无需处理 |

---

## 9. 建议的起手式

新会话第一句可以直接用：

> 读一下工作区里的 `HANDOFF.md` 和 `PROJECT-BRIEF.md`，然后从 M0 开始搭 1.21.1 NeoForge 工程骨架。环境和版本信息都在 HANDOFF 里，代理已配好。

如果新会话表现出一头雾水的迹象，先把 `HANDOFF.md` 第 0、1、6 节贴给它。

---

## 10. 完成情况自查

- [x] 上游代码已拉取并分析
- [x] 目标版本 API 已逐条核对（AE2 19.2.0-beta / JEI 19.76.1.482）
- [x] 逐文件改动清单（`PORTING-PLAN-1.21.1.md`）
- [x] 需求与决策固化（`PROJECT-BRIEF.md`）
- [x] 环境体检（JDK / 内存 / 磁盘 / 代理 / IDE）
- [x] 网络可用性实测
- [ ] M0 工程骨架
- [ ] M1 排序核心
- [ ] M2 按钮交互
- [ ] M3 JEI 历史
- [ ] M4 收尾打包
