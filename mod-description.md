# Applied Enough Items — Description 文本集

分三层使用：一句话给平台摘要，纯文本给 `neoforge.mods.toml`，Markdown 给 CurseForge / Modrinth 正文。

> 2026-12-05 修订：JEI 19 已移除“查询历史”排序阶段，上游那个功能在 1.21.1 上没有对应物，已从实现和文案中删除。名称排序改为按语言排序（中文拼音），文案同步更新。同日另：移除配置界面项，模式改存 `config/applied_enough_items-client.json`（由终端内按钮读写）。

---

## 1. 一句话摘要

用在 CurseForge 的 Summary 字段、Modrinth 的简介字段（限 100 字符左右）。

```
Brings JEI's sort order to Applied Energistics 2 terminals.
```

中文备用：

```
把 JEI 的排序带进 AE2 终端。
```

---

## 2. neoforge.mods.toml 用（纯文本，无 Markdown）

TOML 里显示在模组列表的 tooltip 中，**不解析 Markdown**，所以这里不能出现 `##`、`**`、列表符号。多行用 `'''` 包裹。

```toml
description = '''Brings JEI's ingredient order to Applied Energistics 2 terminals.

Items and fluids in ME terminals, ME chests and other AE2 storage screens are grouped by mod and ordered the same way they appear in JEI.

Client-side only. Requires Applied Energistics 2; JEI itself is optional.'''
```

---

## 3. 完整页面描述（Markdown）

```
## Applied Enough Items

AE2 has its own idea of how things should be sorted. JEI has the one you actually expect. This mod makes them agree.

Applied Enough Items replaces the sort button in AE2's ME terminals, ME chests and other storage screens with a JEI-style sort order. Items and fluids are grouped by mod — vanilla first — and then follow the same sequence as JEI's ingredient list and the creative inventory tabs, so what you see in JEI is what you see in your terminal.

### Features

- **JEI sort order in AE2** — the same mod grouping and item order you're used to from JEI, applied to every AE2 storage screen
- **Four sort modes** — JEI, item name, amount and mod, cycled by the button in the terminal (right-click goes backwards)
- **Name sort that makes sense** — Chinese names are ordered by pinyin rather than Unicode code point; other languages use their own collation rules
- **Remembers your choice** — the mode is saved to `config/applied_enough_items-client.json`, so it survives a restart. No config-screen entry: the terminal button is the single place it changes

### Requirements

- Applied Energistics 2
- Minecraft 1.21.1 / NeoForge 21.1+
- Just Enough Items (optional — the ordering is reimplemented, not delegated to JEI)

### Notes

Client-side only — install it on your client, not the server. Sorting is a display concern; nothing about your ME network changes.

### Credits

Originally created by AqumpusAXY and JasmineRain. Ported to 1.21.1 NeoForge by Astra.
Licensed under LGPLv3. Contains code derived from Applied Energistics 2.
```

---

## 4. 中文版（论坛 / MCBBS / 群内发布用）

```
## Applied Enough Items

AE2 有自己的一套排序，JEI 有一套你更习惯的。这个模组让它们统一。

Applied Enough Items 把 AE2 的 ME 终端、ME 箱子等存储界面的排序按钮，换成 JEI 风格的排序顺序：物品和流体先按模组归组，原版排在最前，组内顺序与 JEI 的物品列表、创造模式物品栏标签一致——你在 JEI 里看到的顺序，就是终端里的顺序。

### 特性

- **JEI 排序** —— 把 JEI 的模组分组与物品顺序搬到每一个 AE2 存储界面
- **四种排序模式** —— JEI、物品名称、数量、模组，终端里的按钮点击循环（右键反向）
- **名称排序终于说得通** —— 中文按拼音排序，不再是按 Unicode 码点乱排；其他语言按其自身规则
- **记住你的选择** —— 模式写入 `config/applied_enough_items-client.json`，重启后仍保留。没有配置界面项，终端里的按钮是唯一的切换入口

### 依赖

- Applied Energistics 2
- Minecraft 1.21.1 / NeoForge 21.1+
- Just Enough Items（可选，排序逻辑为本模组自行实现，不依赖 JEI）

### 说明

纯客户端模组，装在客户端即可。排序是显示层面的行为，不改变 ME 网络的任何数据。

### 致谢

原作者 AqumpusAXY 与 JasmineRain，本版本为 1.21.1 NeoForge 移植（Astra）。
LGPLv3 协议，包含源自 Applied Energistics 2 的代码。
```

---

## 写作时的三个约定

1. **功能条目必须与实现一致**。目前实现是：JEI / 名称 / 数量 / 模组四模式、终端内按钮、模式存于 `config/applied_enough_items-client.json`（**没有**配置界面项）。没有查询历史，别写回去。
2. **"vanilla first" 已兑现**：模组顺序按显示名字母序，`minecraft` 强制第一（原上游用 `modId.hashCode()`，顺序随机，已修）。
3. **`'''` 内不能出现 `'''`**。改文案时留意，三个连续单引号会提前闭合字符串。
