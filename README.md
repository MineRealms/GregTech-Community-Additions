# GT Community Additions — MineRealms Edition

> **MineRealms Edition** —— 本仓库是 GTCA 的多版本移植/维护分支（Stonecutter 双节点：Minecraft 1.20.1-Forge 与 1.21.1-NeoForge），不是上游原版。

## 上游与署名

本模组原作者为 **mordgren** 与 **sensesgone**，原仓库：<https://github.com/mordgren/gtca/>。
本分支由 MineRealms 维护，fork 来源：<https://github.com/MineRealms/GregTech-Community-Additions.git>。
原有版权声明与 **LGPL-3.0** 协议保持不变，未修改或移除任何上游署名。

## 模组内容

GTCA（GT Community Additions）是 GTCEu Modern 的附加模组，扩充了多方块机器、材料与化工生产线：

- 太空电梯与太空采矿体系（小行星、空间采矿配方与 Plasma 层级）
- 空间装配器、空间泵等太空主题设备
- 化工产线：净化单元、酸剂量单元、热流体输入仓、化学发电等
- PCB 厂、纳米锻炉等进阶机器
- 新增材料、配方与数据生成，并可与可选的 **GTNN** 联动（GTNN 仍为可选依赖，非硬依赖）

## 构建

这是一个 Stonecutter 多版本工程，canonical（主版本）节点为 `1.20.1-forge`：

```bash
./gradlew stonecutterGenerate          # 确认两个 node 被识别
./gradlew :1.20.1-forge:build          # 构建 Forge 1.20.1
./gradlew :1.21.1-neoforge:build       # 构建 NeoForge 1.21.1（移植中）
./gradlew buildAndCollect              # 构建并汇总两个节点产物
```

## 许可证 / License

原项目采用 **LGPL-3.0 license**（`mod_license` 保持原值）。本分支沿用该协议，详情见上游仓库。
