# Applied Enough Items

|                      |          |
| -------------------- | -------- |
| [English](README.md) | **简体中文** |

> **上游项目：** [Applied Enough Items](https://github.com/AquentisAXY/applied-enough-items)，作者 AqumpusAXY、JasmineRain，面向 Minecraft 1.20.1 / Forge。本仓库是它的 1.21.1 / NeoForge 移植版。

把 JEI 的物品顺序带进 AE2 的存储终端。

AE2 有自己的一套排序，JEI 有一套你更习惯的。这个模组让它们统一：ME 终端、ME 箱子以及其他 AE2 存储界面里的物品和流体，会先按模组归组，组内顺序与 JEI 的物品列表一致。

纯客户端模组。

## 功能

- **AE2 里的 JEI 顺序** —— 先按模组分组（`minecraft` 在最前），再按创造模式物品栏中的位置排列，而这正是 JEI 构建物品列表的依据。
- **四种排序模式** —— JEI、物品名称、数量、模组。终端里的排序按钮点击循环切换，右键反向。
- **JEI 是可选的** —— 排序逻辑在本模组内重新实现，不调用 JEI 的 API。

## 环境要求

|             |                  |
| ----------- | ---------------- |
| Minecraft   | 1.21.1           |
| 加载器         | NeoForge 21.1+   |
| 应用能源 2（AE2） | 19.2+（1.21.1 分支） |
| JEI         | 可选               |

JEI 只在你想两边对照时才有用——而"对照"恰好是这个模组的初衷。排序本身不依赖它。

## 安装

把 jar 放进 `mods` 文件夹即可。

如果在开服：只装在客户端就够了。装在服务端也没有坏处，所有 mixin 都只注册在客户端侧。

## JEI 顺序是怎么来的

JEI 分阶段排序，每一阶段只处理上一阶段留下的并列项：

1. 模组名（原版在前，其余按显示名）；
2. 物品类型（物品在流体之前）；
3. 在创造模式物品栏中的位置。

创造栏位置取自与 JEI 相同的来源：所有 `CATEGORY` 类型标签页，以完整权限构建，外加各标签页搜索页里的物品。标记为 `hidden_from_recipe_viewers` 的标签页**故意不跳过**——这些物品同样存在于 AE2 仓库里，必须给它们一个位置，否则会全部堆到列表末尾。

最后还有一级名称比较，用来处理前面无法区分的项：共用同一个创造栏槽位的子类型（药水、附魔书），以及根本不出现在任何创造栏里的物品。没有这一级，它们的顺序会随哈希迭代跳动，每次刷新都可能不一样。

## 配置

模式保存在 `config/applied_enough_items-client.json`：

```json
{
  "sortOrder": "jei"
}
```

可选值为小写的 `jei`、`name`、`amount`、`mod`。关掉游戏后手动改可以生效；无法识别的值会静默回退到 `jei`，不会让终端出错。

模组配置界面里没有对应项是刻意的：终端按钮是唯一改动这个值的地方。

## 兼容性说明

- 不出现在任何创造栏的物品（战利品表、数据包物品），排在该模组已有物品之后，按名称排序。
- 共用创造栏槽位的子类型（药水、附魔书）按名称兜底，不再随哈希顺序变化。
- 某个模组的创造栏构建时抛异常，只会跳过该标签页并记录警告，不会拖垮整个列表。
- 复用了 AE2 `Repo` 的第三方终端，会遵循本模组的排序规则；但只有继承 `MEStorageScreen` 的界面才会被替换按钮，自带工具栏的界面仍保留 AE2 原版按钮。
- 不要和其他同样替换 AE2 比较器的模组同时使用——谁生效取决于加载顺序。

## 构建

```bash
./gradlew build
```

产物在 `build/libs`。需要 JDK 21，其余由 Gradle wrapper 下载。

维护者文档（模块划分、mixin 清单、数据流、性能数据、排错）见 [`docs/TECHNICAL.md`](docs/TECHNICAL.md)。

## 许可

GNU LGPL v3.0，与上游项目一致，详见 [`LICENSE`](LICENSE)。

原作者 **AqumpusAXY** 与 **JasmineRain**（[`applied-enough-items`](https://github.com/AquentisAXY/applied-enough-items)）。本版本为 Minecraft 1.21.1 / NeoForge 移植版，包含源自 Applied Energistics 2 的代码。
