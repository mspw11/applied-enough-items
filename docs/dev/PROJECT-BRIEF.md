# 项目简报：Applied Enough Items → 1.21.1 NeoForge

> 本文件说明"做什么、为什么、做到哪一步"。具体怎么干见同目录 `HANDOFF.md`，逐文件改动见 `PORTING-PLAN-1.21.1.md`。

---

## 一、项目是什么

把开源模组 **Applied Enough Items** 从 Minecraft 1.20.1 Forge 移植到 **Minecraft 1.21.1 + NeoForge**。

这个模组解决一个具体痛点：AE2（应用能源2）的 ME 终端自带排序只有"名称 / 数量 / mod"三种，而 JEI 的物品列表是"按创造模式标签页顺序 + 最近查看优先"排的。玩家在两套界面之间来回切换时，物品位置对不上，找东西很别扭。这个模组让 AE2 终端直接采用 JEI 的排序逻辑。

**它不是"新增一个界面"，而是"换掉 AE2 的比较器"**——整个模组没有方块、没有物品、没有网络包，是纯客户端 GUI 补丁。

## 二、来源与协议

| 项 | 值 |
|---|---|
| 上游仓库 | `https://github.com/AquentisAXY/applied-enough-items` |
| 已拉取位置 | 旧工作区 `applied-enough-items/`，main 分支，commit `2a7543e` |
| 原作者 | AqumpusAXY、JasmineRain |
| 协议 | **GNU LGPLv3**（部分代码派生自 AE2，同为 LGPLv3） |
| 原始版本 | 1.20.1 Forge 47.4.10，AE2 15.4.10，JEI 15.20.0.117 |
| 规模 | 19 个 Java 源文件，约 800 行 |

**协议义务**：移植版必须继续以 LGPLv3 发布，保留原版权头和"modified for Applied Enough Items"声明，并注明派生自 AE2。不能改成闭源或 MIT。

## 三、功能需求

| 编号 | 需求 | 优先级 |
|---|---|---|
| F1 | ME 终端、ME 箱子等所有 AE2 存储界面的物品列表按 JEI 逻辑排序 | 必须 |
| F2 | JEI 排序为 5 级优先：mod → JEI 查找历史 → 物品/流体类型 → 创造模式标签页顺序 → 流体注册顺序 | 必须 |
| F3 | 终端排序按钮循环 4 种模式（JEI / 名称 / 数量 / mod），左键正向、右键反向 | 必须 |
| F4 | 排序模式切换后持久化到客户端配置文件，重启保留 | 必须 |
| F5 | 按钮 tooltip 中英文 | 必须 |
| F6 | 与 AE2 1.21.1 自带的 pinned 行（固定物品，最多 9 个）共存，不冲突 | 必须 |
| F7 | 历史置顶可通过配置关闭 | 建议 |

**F2 的排序细节**（照搬原项目，但修掉 mod 排序的 bug）：

1. **mod 优先**：`minecraft` 永远第一，其余按 modId 字母序（原项目用 `hashCode` 兜底，是 bug，移植时改掉）
2. **JEI 历史**：最近在 JEI 里查看过的 18 个物品/流体排在同 mod 的前面，索引越小越靠前
3. **类型**：物品在前，流体在后，其它类型最后
4. **创造标签页**：按 `CreativeModeTab` 注册顺序展开每个标签页的物品，先出现的排前面
5. **流体注册顺序**：按 `BuiltInRegistries.FLUID` 的顺序

## 四、明确不做的部分

- 不改服务端逻辑、不做网络同步（AE2 的 `Repo` 是纯客户端视图，排序本来就只是客户端行为）
- 不新增方块、物品、配方、GUI 界面
- 不试图给 AE2 加"排序器注册 API"（AE2 没有这个扩展点，只能劫持）
- 不兼容 1.20.1 以外的其它版本（本次只做 1.21.1）

## 五、技术环境锁定

| 组件 | 版本 | 备注 |
|---|---|---|
| Minecraft | 1.21.1 | |
| NeoForge | 21.1.169+ | AE2 19.2.0-beta 的最低要求 |
| Java | 21 | 编译与运行 |
| Gradle | 8.10.2 | |
| ModDevGradle | 2.0.74 | `net.neoforged.moddev` |
| AE2 | `appeng:appliedenergistics2:19.2.0-beta` | modmaven.dev；稳定版可用 19.0.27 |
| JEI | `mezz.jei:jei-1.21.1-neoforge:19.76.1.482` | maven.blamejared.com |
| GuideME | `org.appliedenergistics:guideme:21.1.1` | AE2 传递依赖，编译期需要 |
| Parchment | MC `1.21` / mappings `2024.07.07` | 只为参数名，可选 |

> 建议在 `gradle.properties` 里锁死 AE2 版本。AE2 小版本更新可能改动 `Repo` / `MEStorageScreen` 的内部结构，导致 mixin 目标漂移。

## 六、已定的技术决策

| # | 决策 | 理由 |
|---|---|---|
| D1 | 用 ModDevGradle 2.0.74，不用 ForgeGradle | 1.21.1 的官方工具链，NeoForge 自己也在用（AE2 的 build.gradle 可作参考） |
| D2 | Mixin 通过 `neoforge.mods.toml` 的 `[[mixins]]` 声明，不引入 MixinGradle | NeoForge 1.20.5+ 原生支持，少一层插件依赖 |
| D3 | 不生成 refmap | 所有 mixin 目标都是 AE2/JEI 的类（`remap = false`），不涉及 Minecraft 混淆名 |
| D4 | 删除 `KeySortersMixin` | `RepoMixin` 在 HEAD 处就 `setReturnValue`，这条链路永远走不到，纯冗余 |
| D5 | 删除 `JeiGuiStarterMixin`，改为 `LookupHistoryMixin` | 1.21.1 的 `JeiGuiStarter.start` 签名从 50+ 局部变量变成 2 个参数，`LocalCapture.CAPTURE_FAILHARD` 必然失败 |
| D6 | 保持"劫持比较器"的架构，不做扩展点 | AE2 没有排序器注册 API，唯一可行路径是注入 `Repo.getComparator` |
| D7 | 保留 4 种排序模式 | 与原项目行为一致，用户已习惯 |
| D8 | 纯客户端 mod，`displayTest = "IGNORE_ALL_VERSION"` | 服务端不需要安装，避免联机被判"缺少模组" |
| D9 | 项目放 `E:/mcmods/applied-enough-items-1.21.1` | 避开中文路径（旧工作区含"开发区"），NeoForm 反编译对外部工具链的路径敏感 |
| D10 | 移植版版本号从 `2.0.0` 起 | 与上游 1.1.0 区分，表明是大版本跃迁 |

## 七、未决问题（需要拍板，不阻塞 M0）

| # | 问题 | 选项 | 建议 |
|---|---|---|---|
| Q1 | JEI 历史置顶是否保留 | 保留 / 砍掉 / 保留但默认关闭 | 保留 + 加配置开关，默认开 |
| Q2 | 默认排序模式 | JEI / 名称（AE2 原生） | JEI，符合模组本意 |
| Q3 | 是否保留"数量"模式 | 保留 / 砍掉 | 保留，这个模式来自 AE2 原生，不是 JEI |

即使不回答，M0-M2 也能照常推进；Q1 在 M3 之前定就行。

## 八、里程碑计划

| 阶段 | 内容 | 产出 | 验收 | 预估 |
|---|---|---|---|---|
| **M0** | 工程骨架 | 能编译、能启动的空模组 | `runClient` 进主菜单，日志有模组加载、无 mixin 报错 | 0.5 天 |
| **M1** | 排序核心 | 比较器 + 三个索引表 + `RepoMixin` | 改配置文件能验证 4 种排序都生效（此时还没有按钮） | 1 天 |
| **M2** | 按钮与交互 | 自定义按钮 + `MEStorageScreenMixin` + 两个 accessor | 4 种模式可点、右键反向、立即重排、图标对齐 | 0.5 天 |
| **M3** | JEI 历史 | `LookupHistoryMixin` + `JEIHistoryOrder` | JEI 里查 3 个物品，回终端它们排最前且"最近优先" | 0.5 天 |
| **M4** | 收尾 | 修 bug、打包、干净实例实测 | 只装 AE2+JEI 的全新实例无崩溃 | 0.5 天 |

**总计约 3 个工作日**，其中调试占四成。

## 九、验收标准（全部满足才算完成）

1. `./gradlew build` 通过；`runClient` 能进游戏，`latest.log` 无 mixin apply 失败、无 `NoSuchMethodError`
2. ME 终端排序按钮循环 4 种模式，左键正向、右键反向，切换后列表**立即**重排
3. JEI 模式下：同 mod 内先按 JEI 历史、再按创造标签页顺序；流体排在所有物品之后
4. 重启游戏后排序模式保持不变
5. 与 AE2 自带 pinned 行同时使用时，固定行仍在最上方，物品不错位、不崩溃
6. 中文环境下 tooltip 显示"排序按 / JEI / 物品名称 / 物品数量 / 模组"
