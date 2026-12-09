# 技术文档

面向维护者与贡献者。用户向的安装说明、功能描述在 [`../README.md`](../README.md)。

---

## 1. 这个模组在做什么

AE2 的存储终端（ME 终端、ME 箱子、便携元件……）自带三种排序：名称、数量、模组。这个模组做两件事：

1. **接管排序比较器**，把"名称/数量/模组"换成"JEI 顺序/名称/数量/模组"，其中 JEI 顺序指的是 JEI 物品列表的分组与先后。
2. **替换终端里的排序按钮**，让它在这四种模式间循环，并把选择写盘。

除此之外没有新增方块、物品、菜单或网络包。

---

## 2. 为什么是纯客户端

排序是显示层行为：服务端只负责把"仓库里有什么"同步过来，客户端决定怎么摆放。因此：

- 比较器注入点在客户端类 `appeng.client.gui.me.common.Repo`；
- 所有 mixin 登记在 `applied_enough_items.mixins.json` 的 `client` 数组里，专用服务器不会应用；
- `neoforge.mods.toml` 里 `displayTest="IGNORE_ALL_VERSION"`，连未安装本模组的服务器时不会被判为版本不匹配。

服务端装与不装都能用，装上也只会加载主类（空构造函数）。

---

## 3. 代码结构

```
com.astra.aei
├── AppliedEnoughItems            模组入口，只持有 MODID 与 LOGGER
├── client
│   ├── ClientInit                进世界时预建索引表
│   └── gui/SortOrderButton       四态排序按钮
├── config
│   ├── CustomSortOrder           枚举：JEI / NAME / AMOUNT / MOD
│   └── SortOrderStore            读写 config/applied_enough_items-client.json
├── mixin/ae2
│   ├── RepoMixin                 接管 Repo#getComparator
│   ├── MEStorageScreenMixin      构造末尾替换排序按钮
│   ├── AEBaseScreenAccessor      取 AEBaseScreen#verticalToolbar
│   └── VerticalButtonBarAccessor 取 VerticalButtonBar#buttons
└── sort
    ├── JEISortComparator         四种模式的比较器常量
    ├── NameOrder                 按语言排序（中文拼音）
    ├── ModNameOrder              mod id → 顺序号
    ├── ItemCreativeModeTabOrder  物品 → 创造栏位置
    └── FluidRegistrationOrder    流体 → 注册顺序
```

依赖方向是单向的：`mixin` 依赖 `config` 与 `sort`，`sort` 之间只向下依赖索引表，没有反向引用。

---

## 4. 一次排序的完整路径

```
打开终端
  └─ MEStorageScreen 构造
       ├─ new SortOrderButton(...) 之前，AE2 先建好自己的 sortByToggle 并加进 verticalToolbar
       └─ [MEStorageScreenMixin @RETURN] 把 toolbar 里那个按钮原位换成 SortOrderButton

服务端同步仓库内容
  └─ Repo.update() → Repo.updateView()
       └─ view.sort(getComparator(sortOrder, sortDir))
            └─ [RepoMixin @HEAD] 直接返回本模组的比较器
                 └─ 逐对比较 GridInventoryEntry，经 AEKey 查索引表
```

关键点：**按钮和比较器是两条独立的线**。比较器只读 `SortOrderStore`，不关心按钮点击；按钮只写 `SortOrderStore` 并触发一次 `repo.updateView()`。所以即使某个第三方界面没有我们的按钮，排序依然按存储值生效。

---

## 5. 四种排序模式

### 5.1 JEI（默认）

复刻 JEI 19 的 `IngredientSortStage` 默认阶段，逐级 tie-break：

| 阶段 | 依据 | 实现 |
|---|---|---|
| 1 | 模组顺序 | `ModNameOrder`：mc 强制第一，其余按模组显示名 |
| 2 | 物品类型 | 物品 < 流体 < 其他 |
| 3 | 创造栏位置 | `ItemCreativeModeTabOrder`（物品） |
| 4 | 注册顺序 | `FluidRegistrationOrder`（流体） |
| 5 | 名称 | `NameOrder`，兜底 |

第 5 级不是 JEI 的阶段，是本模组加的：药水、附魔书这类"多个子类型共用同一个创造栏槽位"的 key，以及不在任何创造栏里的物品（战利品表、数据包物品），前四级全都相等。没有兜底时它们的顺序取决于哈希迭代，每次刷新都可能跳。

**不使用 JEI API。** 排序规则是照着 JEI 的列表构建逻辑复刻的，运行时不引用任何 `mezz.jei` 类，这也是 JEI 依赖可以从 `required` 降到 `optional` 的原因。

### 5.2 NAME

用 `java.text.Collator`，locale 取游戏当前语言（`LanguageManager#getSelected`，`zh_cn` → `zh-CN`）。中文按拼音，英文按字母。

AE2 原版是 `getDisplayName().getString()` + `CASE_INSENSITIVE_ORDER`，即逐 UTF-16 码点比较。中文界面下等于按 Unicode 码点排，和读音无关，看起来像随机——AE2 源码 `KeySorters` 里对此挂着 FIXME。本模组没有沿用它。

`Collator` 强度设为 `SECONDARY`（字母优先、大小写/重音其次）。三级兜底：CollationKey → 忽略大小写字符串 → 注册名 id，保证同名 key 顺序确定。

### 5.3 AMOUNT / MOD

数量排序直接复用 AE2 的 `Repo.AMOUNT_ASC/DESC`。模组排序与 AE2 的 `KeySorters.MOD_ASC` 结构一致（modId 分组 + 名称 tie-break），差别只在名称这一级：原版用 `String::compareToIgnoreCase`，这里用 `NameOrder`。

---

## 6. 索引表

| 表 | 构建时机 | 依赖 | 未命中 |
|---|---|---|---|
| `ModNameOrder.ranks()` | 首次调用 | `ModList` | `MAX_VALUE` |
| `ItemCreativeModeTabOrder` | `ClientInit`（LoggingIn），失败则首次 `getRank` 重试 | 需要 `ClientLevel`（feature flags + 动态注册表） | `MAX_VALUE` |
| `FluidRegistrationOrder` | `ClientInit`，失败则首次 `getRank` 重试 | `BuiltInRegistries.FLUID` | `MAX_VALUE` |

三张表都是"构建一次、整局复用"，并带懒加载兜底：任何一张表因为调用时机太早而没建成，下一次比较时会自动重试，而不是把所有 key 都判成同一个等级。

`ItemCreativeModeTabOrder` 的遍历与 JEI 的 `ItemStackListFactory` 对齐：

- 只遍历 `CreativeModeTab.Type.CATEGORY`；
- `buildContents` 用 `hasPermissions = true`；
- 额外收 `getSearchTabDisplayItems()`；
- 单个标签页抛异常只跳过该页并打警告，不影响整体；
- **故意不跳过** `hidden_from_recipe_viewers` 标签页——JEI 会跳过，但那些物品仍存在于 AE2 仓库里，没有位置就会全部堆到末尾。

---

## 7. Mixin 清单

| 类 | 目标 | 注入点 | 作用 |
|---|---|---|---|
| `RepoMixin` | `Repo` | `getComparator` HEAD, cancellable | 返回本模组比较器 |
| `MEStorageScreenMixin` | `MEStorageScreen` | `<init>` RETURN | 原位替换排序按钮 |
| `AEBaseScreenAccessor` | `AEBaseScreen` | `@Accessor("verticalToolbar")` | 拿到左侧工具栏 |
| `VerticalButtonBarAccessor` | `VerticalButtonBar` | `@Accessor("buttons")` | 拿到按钮列表 |

全部 `remap = false`（目标都是 AE2 的类，不是 Minecraft 类），因此不需要 refmap。

**为什么用 `@Accessor` 而不是 `@Shadow`：** `AEBaseScreen#verticalToolbar` 是 private，`VerticalButtonBar#buttons` 也是 private，且没有公开访问器；用 accessor mixin 比在 `MEStorageScreenMixin` 里 shadow 父类字段更清晰。

**为什么 HEAD + `setReturnValue` 而不是 `@Overwrite`：** `Repo#getComparator` 是纯函数（只根据参数选比较器并返回），在 HEAD 取消并返回不会丢掉任何副作用；而 `@Overwrite` 对目标方法的签名变化极其敏感。

**按钮为什么在构造末尾替换：** AE2 在构造函数里创建 `sortByToggle` 并加入 toolbar，之后 `init()` 才把 toolbar 的内容搬到屏幕上。在 `<init>` 的 RETURN 处替换，屏幕只会看到新按钮，且位置、间距与原来完全一致。`style.isSortable()` 为 false 的界面（如样板编码终端）直接跳过。

---

## 8. 性能

- 排序复杂度 O(n log n)，每次比较 3～4 次哈希查表，常数极小。
- 2100 条 key 的全量排序实测：缓存命中约 0.6 ms，首次（CollationKey 全冷）约 2.7 ms。
- `CollationKey` 按显示名缓存，上限 16384 条，超过则整体清空（重建比逐条淘汰便宜）。
- 游戏语言切换时 `Collator` 与缓存一起重建。
- 索引表在进世界时构建一次；万人级整合包首次进世界可能有一瞬卡顿，之后不再重复。

---

## 9. 兼容性与已知边界

- **第三方 AE2 终端**：只要界面用的是 `Repo`，排序就按本模组规则生效；但按钮替换只覆盖 `MEStorageScreen` 的子类。若某个附属模组自己写界面又复用 `Repo`，会出现"排序生效但按钮还是原版、点了不动"。这种情况需要为该界面单独写一个替换 mixin。
- **不在任何创造栏的物品**：排在所在模组的最后，按名称排序。
- **共用创造栏槽位的子类型**：按名称兜底，不再随哈希跳动。
- **AE2 版本**：依赖声明为 `[19.2.0,20)`。20.x 若重写 `Repo#getComparator`，mixin 会失败而不是静默错排——这是有意的。
- **其他排序模组**：若同样注入 `Repo#getComparator`，加载顺序决定谁生效，不建议共存。

---

## 10. 排错

| 现象 | 先查什么 |
|---|---|
| 模组列表里没有 | `latest.log` 搜 `applied_enough_items`；确认 jar 在客户端 `mods/` |
| 排序完全没变 | 日志搜 `Mixing aei.RepoMixin`；确认 AE2 版本在范围内 |
| 按钮还是原版 | `Mixing aei.MEStorageScreenMixin`；确认界面是 `MEStorageScreen` 子类 |
| 按钮点了图标不变 | `config/applied_enough_items-client.json` 是否可写；日志有无 `Could not save sort order` |
| 中文名排序乱 | 确认游戏语言是中文；`NameOrder` 的 locale 取自 `LanguageManager` |
| 部分物品堆在末尾 | 这些物品不在任何创造栏，属预期；可在 JEI 里对照确认 |

日志里所有本模组输出都带 `Applied Enough Items` 或 `com.astra.aei` 前缀。

---

## 11. 发布检查清单

1. `./gradlew build`，产物在 `build/libs/`；
2. 确认 jar 内含 `LICENSE`、`META-INF/neoforge.mods.toml`、`icon.png`、`assets/applied_enough_items/`；
3. 确认 `neoforge.mods.toml` 的依赖范围未被 MDK 默认值写死成具体 NeoForge 版本；
4. 干净实例（仅 AE2 + 本模组，不装 JEI）启动一次，确认四种模式都能用；
5. 更新 `gradle.properties` 的 `mod_version` 与 `README` 的版本说明；
6. 打 tag 并推送。
