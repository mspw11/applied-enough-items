# Applied Enough Items：1.20.1 Forge → 1.21.1 NeoForge 移植清单

> 原项目：`AquentisAXY/applied-enough-items`，1.20.1 Forge 47.4.10，LGPLv3。
> 目标：Minecraft 1.21.1 + NeoForge 21.1.x，保持原有功能与 LGPLv3 协议。

---

## 0. 目标与边界

**做什么**：让 AE2 的 ME 终端 / ME 箱子按 JEI 的逻辑排序（mod → 查找历史 → 物品/流体类型 → 创造模式标签页顺序 → 流体注册顺序），并提供 4 种排序模式（JEI / 名称 / 数量 / mod）。

**不做什么**：不改服务端逻辑、不加方块物品、不做网络同步。排序仍然只在客户端生效——这一点和原项目一致，因为 AE2 的 `Repo` 是纯客户端视图。

**验收标准**（全部满足才算完成）：

1. `./gradlew build` 通过，`runClient` 能进游戏且日志无 mixin apply 失败。
2. ME 终端里排序按钮点击可循环 4 种模式，右键反向，切换后列表立即重排。
3. 切到 JEI 模式时，物品按 AE2 自带 mod 顺序 → JEI 查过的物品优先 → 创造标签页顺序排列；流体排在物品之后。
4. 重启游戏后排序模式保持不变。
5. 与 AE2 1.21.1 自带的 pinned 行（固定物品）同时使用时不错位、不崩溃。

---

## 1. 版本锁定

| 组件 | 版本 | 说明 |
|---|---|---|
| Minecraft | 1.21.1 | |
| NeoForge | 21.1.169+ | AE2 19.2.0-beta 的最低要求 |
| Java | 21 | 编译与运行 |
| Gradle | 8.10.2 | ModDevGradle 2.0.74 要求 8.8+ |
| ModDevGradle | 2.0.74 | `net.neoforged.moddev` |
| AE2 | `appeng:appliedenergistics2:19.2.0-beta` | modmaven.dev；稳定版可用 19.0.27 |
| JEI | `mezz.jei:jei-1.21.1-neoforge:19.76.1.482` | maven.blamejared.com |
| GuideME | `org.appliedenergistics:guideme:21.1.1` | AE2 的传递依赖，编译期需要 |
| Parchment | `2024.07.07` / MC `1.21` | 只为参数名，可选 |

> 注意：1.21.1 的 NeoForge 模组 jar 已是 Mojang official 命名，`compileOnly` 直接引 jar 即可，**不需要** `fg.deobf()`。

---

## 2. 工程骨架（全部重写）

### 2.1 需要删除/替换的文件

| 文件 | 处置 |
|---|---|
| `build.gradle` | 重写为 ModDevGradle |
| `settings.gradle` | 增加 `pluginManagement`，声明 ModDevGradle 版本与仓库 |
| `gradle.properties` | 重写全部键值 |
| `gradle/wrapper/gradle-wrapper.properties` | 8.8 → 8.10.2 |
| `src/main/resources/META-INF/mods.toml` | 改名 `neoforge.mods.toml`，格式升级 |

### 2.2 `build.gradle` 要点

```groovy
plugins {
    id 'java'
    id 'net.neoforged.moddev' version '2.0.74'
}

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

neoForge {
    version = "21.1.169"
    parchment {
        minecraftVersion = "1.21"
        mappingsVersion = "2024.07.07"
    }
    runs {
        client { client() }
        server { server() }
    }
    mods {
        appliedenoughitems { sourceSet sourceSets.main }
    }
}

repositories {
    maven { url = "https://modmaven.dev/" }              // AE2
    maven { url = "https://maven.blamejared.com" }       // JEI
    mavenCentral()
}

dependencies {
    compileOnly "appeng:appliedenergistics2:19.2.0-beta"
    compileOnly "mezz.jei:jei-1.21.1-neoforge:19.76.1.482"
    compileOnly "org.appliedenergistics:guideme:21.1.1"

    runtimeOnly "appeng:appliedenergistics2:19.2.0-beta"
    runtimeOnly "mezz.jei:jei-1.21.1-neoforge:19.76.1.482"
    runtimeOnly "org.appliedenergistics:guideme:21.1.1"
}

tasks.withType(JavaCompile).configureEach { options.encoding = 'UTF-8' }
```

**关键变化：不再需要 MixinGradle。** NeoForge 1.20.5+ 支持在 `neoforge.mods.toml` 里声明 mixin 配置：

```toml
[[mixins]]
config = "appliedenoughitems.mixins.json"
```

因为本项目所有 mixin 都指向 AE2 / JEI 的类（`remap = false`），**不需要 refmap，也不需要 annotation processor**，mixins.json 里删掉 `"refmap"` 字段即可。

### 2.3 `neoforge.mods.toml` 要点

- `modLoader = "javafml"`，`loaderVersion = "[4,)"`（NeoForge 的 FML 语言版本）
- `[[mods]]` 里的 `displayTest = "IGNORE_ALL_VERSION"`（纯客户端 mod，服务端无需安装）
- 依赖改写：`neoforge`、`minecraft [1.21.1,1.22)`、`ae2 [19.2.0,)` 且 `ordering = "AFTER"`、`jei [19.76.1,)` 且 `side = "CLIENT"`
- 追加 `[[mixins]]` 块

### 2.4 资源

| 文件 | 改动 |
|---|---|
| `pack.mcmeta` | `pack_format` 15 → **34**，`pack.description` 可保留 |
| `assets/appliedenoughitems/textures/guis/states.png` | 原样保留（16×16，SORT_BY_JEI 图标） |
| `lang/en_us.json`、`zh_cn.json` | key 不变，无需改 |

---

## 3. Java 代码逐文件改动

原项目 19 个源文件 → 新项目 18 个（删 2 加 1）。

### 3.1 入口与配置

| 文件 | 改动 | 风险 |
|---|---|---|
| `AppliedEnoughItems.java` | import 换 `net.neoforged.fml.common.Mod`；构造签名改 `(IEventBus modBus, ModContainer container)`；`FMLJavaModLoadingContext` 删除，改 `container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC)` | 低 |
| `client/ClientInit.java` | `@Mod.EventBusSubscriber(Dist.CLIENT)` → `@EventBusSubscriber(modid = MODID, value = Dist.CLIENT)`；`ClientPlayerNetworkEvent.LoggingIn` 包路径改 `net.neoforged.neoforge.client.event` | 低 |
| `config/ClientConfig.java` | `ForgeConfigSpec` → `net.neoforged.neoforge.common.ModConfigSpec`；`defineEnum` 保持不变；新增 `HISTORY_PINNED`（boolean，默认 true） | 低 |
| `config/CustomSortOrder.java` | 无改动 | — |

### 3.2 排序键（三个静态索引）

| 文件 | 改动 | 风险 |
|---|---|---|
| `sort/FluidRegistrationOrder.java` | **去掉 JEI 内部 API** `mezz.jei.common.platform.Services`，改 `BuiltInRegistries.FLUID.stream()`；`Fluid::isSource` 判据保留 | 中：`BuiltInRegistries` 的 stream 顺序与注册顺序一致，需实测 |
| `sort/ItemCreativeModeTabOrder.java` | ① `ItemDisplayParameters` 构造改为 `(FeatureFlagSet, boolean, HolderLookup.Provider)`，参数来源不变；② `CreativeModeTabs.allTabs()` 建议换成 `registryAccess.lookupOrThrow(Registries.CREATIVE_MODE_TAB).listElements()`（JEI 19.x 的做法，能拿到全部命名空间）；③ `tab.buildContents(params)` 在 1.21.1 仍是 public，可保留 | 中：标签页内容构建时机 |
| `sort/JEIHistoryOrder.java` | ① 输入类型从 `IElement<?>` 改为 `IBookmark`，取 `bookmark.getElement()`；② 首次初始化改 `addFirst`（原代码用 `addLast`，顺序是反的）；③ 用 `VanillaTypes.ITEM_STACK.getCastIngredient(...)` / `FLUID_STACK` 替代手写 instanceof | 低 |

### 3.3 比较器

| 文件 | 改动 | 风险 |
|---|---|---|
| `sort/JEISortComparator.java` | ① **mod 排序改为字母序**：把 `modId.hashCode() & 0x7fffffff` 换成 `modId.compareToIgnoreCase`，并在 `MOD_PRIORITY`（目前只有 `minecraft`）之后按字母排；② 增加 null key 防护；③ `getTypePriority` 仍用 `getClass() ==` 判断 | 低 |
| `util/BoundedLinkedList.java` | 无需改动 | — |
| `util/RepoManager.java` | 建议改 `WeakReference<Repo>`，避免切换屏幕后持有旧 Repo；或者直接删掉，让 `LookupHistoryMixin` 通过 `Minecraft.getInstance().screen` 拿当前屏幕 | 低 |

### 3.4 GUI

| 文件 | 改动 | 风险 |
|---|---|---|
| `gui/CustomIcon.java` | API 全兼容（`Blitter.texture(ResourceLocation,int,int)`、`.src()`、`.dest()`、`.opacity()` 都在），无需改 | 低 |
| `gui/widget/CustomSettingToggleButton.java` | **需要重写渲染**：1.21.1 的 `IconButton.renderWidget` 已改为 hover/focus 三态背景 + `zOffset` 分层绘制。建议不要照抄旧的 `RenderSystem` 写法，改为：`Icon.TOOLBAR_BUTTON_BACKGROUND_HOVER/FOCUS` 判断 + `blitter.dest(x, y+1+yOffset).zOffset(3).blit(g)`；同时 `toggleSetting` 末尾补 `SPEC.save()` | **中高**：这是唯一需要"看效果调"的地方 |
| `localization/CustomButtonToolTips.java` | `LocalizationEnum` 接口在 1.21.1 未变（`getEnglishText` / `getTranslationKey` / `text()`），无需改 | 低 |

### 3.5 Mixin（重点，逐个处置）

| Mixin | 处置 | 说明 |
|---|---|---|
| `AEBaseScreenAccessor` | **保留** | `verticalToolbar` 字段名、类型 `VerticalButtonBar` 均未变 |
| `VerticalButtonBarAccessor` | **保留** | `buttons` 仍是 `private final List<Button>` |
| `RepoMixin` | **保留 + 小改** | `getComparator` 仍是 `private`，注入点不变；`@Shadow` 的 `getKeyComparator` 在 1.21.1 变成 **private**，需把 shadow 声明从 `protected abstract` 改为带方法体的 `private`（或干脆不 shadow，直接调 `KeySorters` 的等价逻辑）；`<init>(IScrollSource, ISortSource)` 签名未变 |
| `MEStorageScreenMixin` | **保留** | 构造签名 `(C, Inventory, Component, ScreenStyle)` 未变；`style` 字段名与 `isSortable()` 未变；按钮替换逻辑（`buttons.set(index, custom)`）仍可用。注意 1.21.1 里 `sortByToggle` 会被 `MEStorageScreen` 的配置同步逻辑（`sortByToggle.set(...)`）更新，替换后它指向一个不可见按钮，无副作用但不优雅 |
| `KeySortersMixin` | **删除** | `RepoMixin` 已在 HEAD 处 `setReturnValue`，这条链路永远走不到，纯冗余；另外 1.21.1 的 `KeySorters` 已变 **package-private**，shadow 成本更高 |
| `JeiGuiStarterMixin` | **删除** | 1.21.1 的 `JeiGuiStarter.start` 签名从 `(IRuntimeRegistration, GuiConfigData...)` 变成 `(IRuntimeRegistration, JeiGuiSortingConfigData)`，局部变量表完全不同，`LocalCapture.CAPTURE_FAILHARD` **必然失败** |
| `LookupHistoryMixin` | **新增** | 见下 |

**新增 `LookupHistoryMixin` 的做法**：

```java
@Mixin(value = LookupHistory.class, remap = false)
public class LookupHistoryMixin {
    @Inject(method = "add", at = @At("TAIL"))
    private void onAdd(IBookmark bookmark, CallbackInfo ci) {
        JEIHistoryOrder.push(bookmark.getElement());
        // 可选：让当前终端立即重排
    }
}
```

1.21.1 的 `LookupHistory` 内部已改存 `List<IBookmark>`，但 `getElements()` 仍返回 `List<IElement<?>>`、`addSourceListChangedListener()` 仍存在。相比原来的"捕获 50 个局部变量再注册监听器"，这个注入点稳定得多，代码量减少约 80 行。

**另一个方案**（可作为 fallback）：`@Inject` 到 `LookupHistory` 构造的 `RETURN`，把 `this` 存到静态字段，再调 `addSourceListChangedListener`。稳定性稍差（要自己维护实例），但能覆盖"非 add 路径"的历史变更（如从磁盘恢复）。

### 3.6 `appliedenoughitems.mixins.json`

```json
{
  "required": true,
  "minVersion": "0.8",
  "package": "github.aqumpusaxy.appliedenoughitems.mixin",
  "compatibilityLevel": "JAVA_21",
  "mixins": [],
  "client": [
    "ae2.AEBaseScreenAccessor",
    "ae2.MEStorageScreenMixin",
    "ae2.RepoMixin",
    "ae2.VerticalButtonBarAccessor",
    "jei.LookupHistoryMixin"
  ],
  "injectors": { "defaultRequire": 1 }
}
```

变化：`compatibilityLevel` → `JAVA_21`；删 `refmap`；删 `KeySortersMixin`、`JeiGuiStarterMixin`；加 `LookupHistoryMixin`；删 `overwrites` 块（本项目没有 overwrite）。

---

## 4. 顺手修的问题（P1，不修也能跑）

| # | 问题 | 修法 |
|---|---|---|
| 1 | 排序模式切换后不持久化 | `toggleSetting` 末尾调 `ClientConfig.SPEC.save()` |
| 2 | mod 排序用 `hashCode` 兜底，顺序随机 | 改 `String::compareToIgnoreCase`（与 JEI 一致） |
| 3 | 历史记录首次初始化顺序反了 | `addLast` → `addFirst` |
| 4 | `RepoManager` 是全局单例，切屏后指向旧 Repo | 改 `WeakReference` 或按屏幕取 |
| 5 | 历史置顶无开关（原作者留了 TODO） | 加 `HISTORY_PINNED` 配置项，比较器里条件拼接 |
| 6 | `KeySortersMixin` 冗余 | 删除 |
| 7 | `AMOUNT` 模式在 `KeySortersMixin` 里 `throw` | 随该 mixin 一起删除，`RepoMixin` 已有 `AMOUNT_ASC/DESC` 分支 |

---

## 5. 分阶段计划

### M0 · 骨架跑通（0.5 天）

- 建目录 `applied-enough-items-1.21.1/`，写 `build.gradle`、`settings.gradle`、`gradle.properties`、wrapper
- 写 `neoforge.mods.toml`（含 `[[mixins]]`）、空的 `mixins.json`、`pack.mcmeta`
- 只放 `AppliedEnoughItems` 主类（注册配置）
- **验收**：`./gradlew runClient` 进主菜单，日志有 mod 加载、无 mixin 报错

### M1 · 排序核心（1 天）

- 迁 `JEISortComparator` + 三个索引类 + `BoundedLinkedList`
- 迁 `RepoMixin`（先不接历史，历史 comparator 返回常量 0）
- **验收**：进游戏开终端，物品按创造标签页顺序排列；切到 NAME/AMOUNT/MOD 都有正确反应（此时还没按钮，用配置文件手改验证）

### M2 · 按钮与交互（0.5 天）

- 迁 `CustomIcon`、`CustomButtonToolTips`、`CustomSettingToggleButton`（重写渲染）
- 迁 `MEStorageScreenMixin` + 两个 accessor
- **验收**：4 种模式可点击循环、右键反向、tooltip 正常、图标位置对齐其它按钮、切换后立即重排

### M3 · JEI 历史（0.5 天）

- 写 `LookupHistoryMixin`，迁 `JEIHistoryOrder`
- 处理 `RepoManager`（或按屏幕取 Repo），保证历史更新后终端能刷新
- **验收**：JEI 里查 3 个物品，回到 ME 终端，这 3 个排在最前且顺序为"最近查看优先"

### M4 · 收尾（0.5 天）

- 修 P1 的 5 个问题
- 打包 `./gradlew build`，把 jar 丢进一个干净的 1.21.1 实例（只装 AE2 + JEI）实测
- 更新 README（版本、依赖、协议声明）、`gradle.properties` 版本号改 `2.0.0`
- **验收**：全新实例无崩溃，`latest.log` 无 warn 级别的 mixin 提示

**总计约 3 个工作日**（调试占比约 40%）。

---

## 6. 风险登记

| 风险 | 概率 | 影响 | 应对 |
|---|---|---|---|
| `CustomSettingToggleButton` 渲染与 1.21.1 的 `IconButton` 风格冲突（错位、背景双层） | 高 | 视觉 | 直接继承 `IconButton` 并复刻其 `renderWidget` 结构，只把 icon 来源换掉；必要时放弃 `IconButton`，改继承 `Button` 自己画 |
| `LookupHistory.add` 会被非"用户查看"路径调用（如书签恢复），污染历史 | 中 | 排序错误 | 加 `source` 判断或只在 `LookupHistory` 的 `add` 被 UI 触发时记录；实测验证 |
| AE2 19.x 小版本间 `Repo` / `MEStorageScreen` 内部变动，mixin 目标漂移 | 中 | 崩溃 | `gradle.properties` 里锁死 AE2 版本；README 注明兼容范围 |
| 创造标签页 `buildContents` 在客户端早期调用会拿到空列表 | 中 | 排序退化为注册顺序 | 保留 `isInitialized` 标志 + 失败重试；实测登录后首次打开终端是否正常 |
| 纯客户端 mod 在多人服被判定为"缺少 mod" | 低 | 无法进服 | `displayTest = "IGNORE_ALL_VERSION"` |
| LGPLv3 合规：`CustomIcon`、`CustomSettingToggleButton` 派生自 AE2 | 低 | 法律 | 保留原版权头与"modified for Applied Enough Items"声明，整体仍以 LGPLv3 发布 |

---

## 7. 待确认的产品决策

1. **历史置顶是否保留**：AE2 1.21.1 自带 `PinnedKeys`（最多 9 个固定物品，独立置顶行）。两套机制并存会让"最上面"有两层。建议保留但默认开启、做成开关。
2. **排序模式的默认值**：原项目默认 `JEI`。移植后保持默认 JEI 还是默认 `NAME`（AE2 原生行为）？建议保持 JEI，符合 mod 本意。
3. **是否支持 `AMOUNT`（数量）模式**：原项目支持，但 JEI 本身没有"按数量"排序，这个名字其实来自 AE2。保留即可。
