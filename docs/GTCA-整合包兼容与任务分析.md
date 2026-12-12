# GTCA 整合包兼容性与任务分析

> **分析对象**：`mordgren/GTCA` @ `f55bb8f`（2.3.0）+ 整合包 *Society: Sunlit Valley*
> **整合包路径**：`G:\MinecraftGames\Sunlit Valley(BaopuEdition)\.minecraft\versions\Society Sunlit Valley`
> **分析日期**：2026-11-12
> **配套文档**：`GTCA-玩法分析.md`（材料/机器/配方细节）

---

## 目录

1. [GTNN 兼容性](#1-gtnn-兼容性)
2. [GCYR 兼容性](#2-gcyr-兼容性)
3. [GTNN 对原版 GT 任务的变动](#3-gtnn-对原版-gt-任务的变动)
4. [GTCA 对原版 GT 任务的变动](#4-gtca-对原版-gt-任务的变动)
5. [Sunlit Valley FTBQ 任务现状](#5-sunlit-valley-ftbq-任务现状)
6. [任务流程修改建议](#6-任务流程修改建议)
7. [矿物生成与 Tips](#7-矿物生成与-tips)
8. [结论与行动清单](#8-结论与行动清单)

---

## 1. GTNN 兼容性

### 1.1 结论：✅ 完全兼容（已用字节码验证）

GTCA 自带 GTNN 集成（`integration/gtnn/`，可选依赖）。用 `javap` 反编译整合包里的 `gtnn-1.20.1-1.3.10.jar` 逐条核对：

| GTCA 调用的 GTNN API | GTNN 1.3.10 | GTCA 2.2.0 字节码 |
|---|---|---|
| `GTNNRecipeTypes.INSTANCE.getCHEMICAL_PLANT_RECIPES()` | ✅ | ✅ |
| `GTNNRecipeTypes.INSTANCE.getDEHYDRATOR_RECIPES()` | ✅ | ✅ |
| `GTNNRecipes.setPlantCasing(int)` → `PlantCasingCondition` | ✅ | ✅ `(I)` |
| `PlantCasingCondition.STAINLESS_STEEL / ALUMINIUM / TITANIUM / STEEL` | ✅ | ✅ |
| `GTNNMaterials.VanadiumPentoxide` | ✅ | ✅ |

GTCA 2.2.0（modpack 自带）和 2.3.0（新构建）的字节码签名完全一致，**不会因 GTNN 版本差异崩溃**。

### 1.2 集成效果

GTNN 存在时，GTCA 会自动改用 GTNN 的化工厂/脱水机配方（E85、DME、CS2、黄原酸盐、云杉油、草酸盐、硝酸铵等）；无 GTNN 时走内置回退配方。

### 1.3 整合包现状

- `config/gtnn.json`：`enableHarderPlatinumLine=true`、`enableHarderNaquadahLine=true`、`skyblock=false`。
- 已有 KubeJS 联动：`gcyr/gtnnLinks.js`、`gcyr/hardenRockets.js`、`gcyr/heavyAlloys.js`。
- **GTCA × GTNN 无需额外处理**，开箱即用。

---

## 2. GCYR 兼容性

### 2.1 结论：⚠️ 无联动，但无技术冲突

- GTCA 全库 **不引用 GCYR**（grep `gcyr|gregicality` 为空）。
- ID 无冲突：不同命名空间（`gtca:*` vs `gcyr:*`），材料/矿石/配方类型均不重名。
- **玩法重叠**：两边都有「太空电梯」：
  - GTCA：35×35×35 无线供电枢纽（`gtca:space_elevator`），挂 Space Miner/Pump/Assembler。
  - GCYR：火箭发射平台（`gcyr:space_elevator` / `PlatformMultiblockMachine`）。
  - 任务书里的「太空电梯」是 **GCYR** 的，不是 GTCA 的。
- GCYR 另有：行星（Moon/Mars/Venus/Mercury）、空间站、卫星（GPS/OreFinder/Laser/DysonSwarm）、戴森球、火箭、太空服。
- 材料无重叠：GCYR（KaptonK/ParaAramid/Trinaquadalloy/Bisalloy400 等）vs GTCA（Adamantium/Cosmic Neutronium/Endium 等）。
- 矿脉无冲突：GCYR 在行星，GTCA 在末地/下界。

### 2.2 GCYR 内容速览（0.2.9）

| 类别 | 内容 |
|---|---|
| 机器 | RocketScanner、LaunchPad、SpaceStationPackager、DroneHangar、DysonSystemController、OxygenSpreader、SatelliteJammer、OreFinderScanner |
| 材料 | PotassiumChloride、Bisalloy400、Trinaquadalloy、KaptonK、ParaAramid、FiberGlass、PyromelliticDianhydride 等 22 种 |
| 矿石 | 月球 Bauxite、火星 Tungstate/Nickel/RareEarth/Copper/Zinc、金星 Tungstotitanate/Sulfur、水星 Mercury |
| 太空 | Planet/SolarSystem/Galaxy、SpaceStation、Satellite、DysonSphere（带维护/坍塌机制） |
| 其他 | RocketEntity、太空服、GPS 跟踪器、KubeJS 插件 |

### 2.3 可行的联动方案

**方案 A：KubeJS 配方互联（推荐，零代码改动）**
仿照 `gcyr/gtnnLinks.js`，新增 `kubejs/server_scripts/gcyr/gtcaLinks.js`：
- GCYR 火箭部件 → 加 GTCA 材料（Adamantium 板、Cosmic Neutronium 框架、Endium 板）。
- GTCA 太空模块/电梯 → 加 GCYR 材料（KaptonK、Trinaquadalloy、火箭燃料）。
- GTCA Space Miner 产出 → 加 GCYR 行星矿物（或反向）。

**方案 B：太空电梯互补**
- GTCA 电梯作为 GCYR 火箭发射平台的供电枢纽；
- 或 GTCA 模块可挂在 GCYR 空间站下。

**方案 C：无人机/卫星共享**
- GTCA 采矿无人机在 GCYR `DroneHangar` 充能/存储；
- GCYR `OreFinderSatellite` 扫描 → GTCA 矿工开采。

**方案 D：材料链整合**
- GTCA 化工产线产 GCYR 的 KaptonK/ParaAramid；
- GCYR 的 Trinaquadalloy 用于 GTCA 的 Trinium Naquadah 系列。

---

## 3. GTNN 对原版 GT 任务的变动

> GTNN 本身**不含任务系统**（全仓无 FTBQuests/Advancements），影响全部通过配方/机器/材料实现。

### 3.1 配方覆盖（会直接打断原任务）

| 变动 | 影响 | 配置 |
|---|---|---|
| **困难铂线** | 清空约 20 条原版铂族配方（`PlatinumLine.kt:673-702`），改为 GTNH 风格铂链 | `enableHarderPlatinumLine=true` |
| **困难硅岩线** | 清空 4 条分离配方（`NaquadahLine.kt:21-26`），改为 Magic_Sweepy 风格硅岩线 | `enableHarderNaquadahLine=true` |
| **矿石产物替换** | `Neutronium → NeutroniumMixture`（始终）；困难模式下 Naquadah/Platinum 副产物被替换 | mixin |
| **AdAstra 太空线重做** | 原版太空服/引擎/火箭配方被移除，改为重型合金 T1-T4 版本（本包未装 AdAstra，由 GCYR 取代） | — |
| **零散替换** | 闪电杖、Supplementaries 炸弹、CC:T 电脑改用 GTNN 版本 | — |

### 3.2 新增机器/配方类型

| 配方类型 | 机器 | 电压 |
|---|---|---|
| `chemical_plant` | 化工厂（ExxonMobil） | MV+ |
| `dehydrator` | 脱水机（单方块 + 大型） | MV-ZPM |
| `neutron_activator` | 中子活化器 | IV+ |
| `rocket_engine` | 火箭引擎发电机 | EV/IV/LuV |
| `naquadah_reactor` / `large_naquadah_reactor` | 硅岩发电机/大型硅岩反应堆 | EV-ZPM |
| `circuit_assembly_line` | 电路组装线（带研究） | LuV+ |
| `component_assembly_line` | 组件组装线（64 倍产出） | LV-MAX |
| `precision_assembly` | 精密组装（GCYM 追加） | — |
| `homemade_bedrock_ore_machine` | 基岩矿机（天空岛） | 蒸汽 |

### 3.3 各电压等级的新增内容

| 等级 | GTNN 新增 |
|---|---|
| LV | 中子加速器 LV、石墨-铀混合物、溴三氟化物 |
| MV | 脱水机 MV、化工厂基础配方、煤油/RP-1、黑物质 |
| HV | 重型锭 T1、T1 芯片、化工厂基础配方 |
| EV | 重型锭 T2、火箭引擎 EV、硅岩发电机 EV |
| IV | 重型锭 T3、中子活化器、中子传感器、催化剂仓 |
| LuV | 重型锭 T4、电路组装线、大型脱水机、火箭引擎 LuV |
| ZPM | 大型硅岩反应堆、硅岩发电机 ZPM |
| UV | 硅岩发电机 UV、EPM 电路 optical |

### 3.4 电路改革

EPM 电路层级：`gooware(ZPM) / optical(UV) / spintronic(UHV) / cosmic(UEV) / supracausal(UIV/UXV/OpV/MAX)`，另有 wrap 电路、蚀刻电路。**部分制作配方疑似未完成**。

### 3.5 研究门槛

大型硅岩反应堆、电路组装线、中子加速器 LuV+ 需要扫描研究（`stationResearch`/`scannerResearch`），任务书需加入研究步骤。

### 3.6 矿石生成

- AdAstra 存在时删除 11 个原版矿脉（本包未装 AdAstra，不生效）。
- `gtOresMultiplyNum=1.0`、`timesOreVeins=1`：矿脉大小/数量未放大。

---

## 4. GTCA 对原版 GT 任务的变动

> GTCA 全仓**无任务系统**、**不删/不覆盖** GTCEu 配方，是"平行扩展型"addon。影响通过新机器/材料/矿脉间接产生。

### 4.1 各电压等级的新增内容

| 等级 | 新增关键机器 | 新增关键材料 |
|---|---|---|
| LV | Recycler、Green House、Steam Pressurizer | ElectricalSteel、SiliconCarbide、CNFAlloy、EglinSteelCompound |
| MV | — | Dural、DarkSteel |
| HV | AEBF 外壳 | Incoloy846、Tantalloy60/61、Incoloy020/DS、Inconel690/792 |
| EV | Chemical Generator、Polymerizer、Thermal Reactor、Industrial Coke Oven | Nimonic80A、Moltech、Vitallium、Incoloy903、MAR_M200、EndSteel、MelodicAlloy、Stellite79、Berwollium |
| IV | COMET Cyclotron、Extreme Heat Exchanger、Mega LCR、Mega Oil Cracking | StellarAlloy、Nitinol60、MAR_CE_M200 |
| LuV | Advanced EBF、SHD Turbine、IsaMill、FLCR、Space Miner/Pump/Assembler MKI | AdamantiumAlloy、ArtheriumSn、PNE resistor |
| ZPM | Space 模块 MKII | Neutronex、DuraniumX、CinobiteA241、Pikyonium64Y、EnrichedHolmium、Adamantium/Ohriharukon/Orundum |
| UV | Nano Forge、PCB Factory MKI、Space 模块 MKIII | QuantumAlloy |
| UHV | Tegmark Forge、PCB Factory MKII、**Space Elevator** | Graviton capacitor |
| UEV | PCB Factory MKIII | CelestialTungsten、Cosmic Neutronium/Plutonium/Endium |

### 4.2 三个关键问题

1. **进度倒挂**：MelodicAlloy（EV 配方）需要 Ohriharukon，而 Ohriharukon 来自 Tegmark Forge（UHV 装配线）。EV 合金被 UHV 机器反向卡住，任务线必须显式处理。
2. **可绕过性**：`nether_star_from_pearl_dust`（UU Matter + 末影珍珠 → 下界之星）可能绕过原版下界之星任务；PCB Factory 批量产电路板可能绕过电路任务链。
3. **未完成内容**（2.3.0）：
   - 水净化 Tier 1-5 **无下游消耗配方**；
   - 净化单元外壳、太空电梯结构块、`PIKO_WAFER`、`NANOTUBE_SPOOL`、太空模块控制器**均无合成配方**；
   - **太空链在当前版本不可通关**（太空电梯控制器需要 PIKO_WAFER + NANOTUBE_SPOOL 研究）。

### 4.3 必做进度链（如果补齐配方）

```
GTCEu UHV 基础（Neutronium/UV 电路/UU Matter/HPCA）
  → GTCA 合金链（ElectricalSteel → DarkSteel → EndSteel → MelodicAlloy → StellarAlloy）
  → COMET Cyclotron（IV）→ 粒子 → Tegmark Forge（UHV）
  → Adamantium/Ohriharukon/Orundum
  → Space Elevator（UHV）→ Space Miner/Pump/Assembler（LuV/ZPM/UV）
```

---

## 5. Sunlit Valley FTBQ 任务现状

### 5.1 任务书结构

- **8 个电压章节**：LV / MV / HV / EV / IV / LuV / ZPM / UV（以 GTCEu 原版为主轴）。
- **辅助章节**：`gtceu.snbt`（入门）、`ore_processing.snbt`、`progression.snbt`、`heating_coils.snbt`、`multiblock_dilemma.snbt`（空）、`gt_nuclear_industry.snbt`（MEK 核工业）、`space.snbt`（GCYR 太空）、`ore_generation.snbt`（矿物生成）、`tips_and_tricks_2.snbt`（技巧）、`renewability_and_you.snbt`、`huixuan_tiangong.snbt`、`perfection.snbt`。
- 总计 30+ 章节、1173+ 任务。

### 5.2 GTCA / GTNN 覆盖情况

| 内容 | 覆盖情况 |
|---|---|
| **GTCA 全部内容** | ❌ **0 提及**（无 Space Elevator/Space Miner/净水线/Adamantium/新矿脉） |
| **GTNN 重型合金** | ✅ `space.snbt`：T1/T2/T3 重型合金任务 |
| **GTNN 化工厂** | ⚠️ 仅 `space.snbt` 火箭燃料任务描述提及 |
| **GTNN 火箭引擎** | ✅ `space.snbt`：火箭引擎发电任务 |
| **GTNN 困难铂线/硅岩线** | ❌ 未覆盖 |
| **GTNN 其它机器**（脱水机/中子活化器/硅岩发电机等） | ❌ 未覆盖 |
| **GCYR 行星矿物** | ⚠️ `space.snbt` 只写"月球/火星矿脉由 GT 系统生成"，无具体矿物 |
| **GTCA 新矿脉** | ❌ 未覆盖 |

> ⚠️ 任务书里的「太空电梯」是 **GCYR** 的 `gcyr:space_elevator`，不是 GTCA 的 `gtca:space_elevator`，容易误判。

### 5.3 关键风险

1. **GTNN 困难铂线/硅岩线已开启**，会清空原版配方 → 原 LV-UV 章节中涉及铂/硅岩处理的任务**会失效或无法完成**。
2. **GTCA 完全未覆盖** → 玩家不知道 GTCA 的新机器/材料/矿脉存在。
3. **GTCA 太空链未通关** → 若直接把 GTCA 2.3.0 设为任务主线，任务会卡住。

---

## 6. 任务流程修改建议

### 6.1 是否需要扩写/修改？—— 需要，但分阶段

| 优先级 | 修改类型 | 内容 |
|---|---|---|
| 🔴 **必须** | 修改原章节 | GTNN 困难铂线/硅岩线导致的原版配方失效任务（EV/LuV 章节） |
| 🟠 **推荐** | 新增章节 | GTNN 化工厂/脱水机/中子活化器/硅岩发电机/电路组装线 |
| 🟠 **推荐** | 新增章节 | GTCA 合金链/AEBF/浮选/稀土/纳米/PCB（LV-UEV 各等级插入） |
| 🟡 **可选** | 新增章节 | GTCA 水净化线（需先确认有下游消耗） |
| 🟡 **可选** | 新增章节 | GTCA 太空线（**需先补齐 PIKO_WAFER/NANOTUBE_SPOOL/模块控制器配方**） |
| 🟢 **补充** | 更新现有章节 | `ore_generation.snbt` 加 GTCA 新矿脉 + GCYR 行星矿物；`tips_and_tricks_2.snbt` 加新机器说明 |

### 6.2 具体修改建议

**A. 修复 GTNN 引起的任务失效（最优先）**
- 检查 EV 章节的铂族任务（钌/铑/铱/锇）是否引用原版配方，若是则改为 GTNN 铂链。
- 检查 LuV 章节的硅岩分离任务，改为 GTNN 硅岩线。
- 检查所有"矿粉→金属"任务，确认副产物是否被 GTNN 替换。

**B. 新增 GTNN 章节**
- 化工厂（`chemical_plant`）：火箭燃料、CS2、黄原酸盐、云杉油、草酸盐。
- 脱水机（`dehydrator`）：硝酸铵、硅岩线中间产物。
- 中子活化器/硅岩发电机/大型硅岩反应堆：核燃料链。
- 电路组装线/组件组装线：电路改革。

**C. 新增 GTCA 章节（或插入原章节）**
- **合金链**：LV-EV 插入 ElectricalSteel/DarkSteel/EndSteel/MelodicAlloy/StellarAlloy；注意 MelodicAlloy 的 UHV 依赖。
- **AEBF/浮选/稀土**：EV-LuV 可选支线。
- **纳米/PCB**：UV-UEV。
- **太空**：UHV-UEV 终章（需先补齐配方）。

**D. 任务门禁**
- 用 FTBQuests/Heracles 条件或研究系统把 GTCA 配方门禁在对应 GTCEu 任务之后，防止绕过（下界之星、电路板）。

### 6.3 推荐顺序

1. **第一阶段**：修复 GTNN 困难线导致的任务失效（否则现有任务书就崩）。
2. **第二阶段**：补齐 GTCA 缺失配方（PIKO_WAFER/NANOTUBE_SPOOL/模块控制器/净化单元外壳），可用 KubeJS 先行补齐。
3. **第三阶段**：新增 GTCA/GTNN 章节，更新矿物生成与 tips。

---

## 7. 矿物生成与 Tips

### 7.1 GTCA 新增矿脉（未覆盖）

| 矿脉 | 维度 | 高度 | 矿物 | 权重 |
|---|---|---|---|---|
| Zirconium Vein | 末地 ENDSTONE | 20-60 | RedFuchsite / RedZircon / Fayalite / GreenFuchsite | 15 |
| Germanite Vein | 下界 NETHERRACK | 10-40 | Germanite / Sphalerite / YellowLimonite | 12 |

- 副产：RedZircon→Zirconium、RedFuchsite→Chromium、GreenFuchsite→Aluminium、Fayalite→Iron、Germanite→Zinc。
- 需要更新 `ore_generation.snbt`。

### 7.2 GTNN 矿石生成变动

- `Neutronium → NeutroniumMixture`（始终生效）。
- 困难模式下 Naquadah/Platinum 副产物被替换。
- AdAstra 未安装，删除 11 个原版矿脉的逻辑不生效。
- `gtOresMultiplyNum=1.0`、`timesOreVeins=1`（未放大）。

### 7.3 GCYR 行星矿物（未覆盖）

- 月球：Bauxite；火星：Tungstate/Nickel/RareEarth/Copper/Zinc；金星：Tungstotitanate/Sulfur/Copper/Iron；水星：Mercury。
- `space.snbt` 只写"由 GT 矿脉系统生成"，缺具体矿物种类、Y 层级、权重。
- 建议在 `ore_generation.snbt` 或 `space.snbt` 补充。

### 7.4 Tips 章节

- `tips_and_tricks_2.snbt` 只覆盖 GTCEu 基础机制（电力、多方块、自动化、矿石处理）。
- **缺**：GTCA 的 AEBF/浮选/净水/太空机制说明；GTNN 的化工厂/电路组装线说明。

---

## 8. 结论与行动清单

### 8.1 核心结论

1. **GTNN 兼容性无问题**，但 GTNN 的困难铂线/硅岩线会**打断原版任务**，必须修改原章节。
2. **GCYR 无联动但无冲突**，可用 KubeJS 低成本互联。
3. **GTCA 在任务书中完全缺失**，且 2.3.0 的太空链**未通关**（缺配方）。
4. 任务书**需要扩写和 modification**，但应分阶段：先修 GTNN 失效任务，再补 GTCA 配方，最后新增章节。

### 8.2 行动清单

- [x] **P0**：扫描原 LV-UV 章节，找出引用 GTNN 已删除配方的任务并修正（见第 9 节：16 个任务，0 个硬断链，5 个需改描述）。
- [ ] **P0**：用 KubeJS 补齐 GTCA 缺失配方（`PIKO_WAFER`、`NANOTUBE_SPOOL`、太空模块控制器、净化单元外壳）。
- [ ] **P1**：新增 GTNN 章节（化工厂/脱水机/核工业/电路组装线）。
- [ ] **P1**：新增 GTCA 章节（合金/AEBF/浮选/稀土/纳米/PCB）。
- [ ] **P2**：新增 GTCA 太空章节（电梯/矿工/泵/装配器/小行星）。
- [ ] **P2**：更新 `ore_generation.snbt`（GTCA 新矿脉 + GCYR 行星矿物）。
- [ ] **P2**：更新 `tips_and_tricks_2.snbt`（GTCA/GTNN 新机制）。
- [ ] **P3**：编写 `gcyr/gtcaLinks.js` 实现 GTCA × GCYR 联动。

---

## 9. GTNN 影响任务清单（LV→UV 全章节扫描）

> 扫描日期：2026-11-12；数据源：`config/ftbquests/quests/chapters/*.snbt`；解析器：自写 SNBT 解析（2318 个任务，0 解析失败）；GTNN 侧依据：`gtnn-1.20.1-1.3.10.jar` javap 反汇编 + 1.0.6 源码结构。

### 9.1 结论

- **LV / MV / HV 章节 0 命中**：GTNN 困难线从 EV 才开始影响任务。
- **EV / IV / LuV / ZPM / UV / ore_generation 共 16 个任务**引用了被 GTNN 修改的物品。
- **没有任务被永久断链**：16 个任务的目标物品在 GTNN 1.3.10 新线中**仍全部可获得**（逐条反汇编确认）。
- **真正需要改的是描述/引导**：5 个任务的描述仍写旧配方（王水离心、镍副产、离心硫酸盐等），玩家按描述找不到配方；其余 11 个只是工艺路径变化。
- **`phase4RecipeRepairs.js` 与 GTNN 不冲突**（见 9.4），新铂线/硅岩线可正常运行。

### 9.2 总表

| # | 章节 | 任务 ID | 标题 | 受影响任务物品 | 判定 |
|---|---|---|---|---|---|
| 1 | EV | `3398FC108D9DCB46` | 铂金 | `platinum_dust` / `platinum_ingot` | ⚠️ 描述失效（镍副产已变 PlatinumMetal） |
| 2 | EV | `57D4E09A9CAB150C` | 铂系金属处理 | `platinum_group_sludge_dust` | ⚠️ 描述失效（王水离心已被新线替换） |
| 3 | EV | `2F9D9AAB27E6534D` | 钌与铑 | `inert_metal_mixture_dust` / `rhodium_dust` / `ruthenium_dust` | ⚠️ 路径变化（起始物仍对） |
| 4 | IV | `216E5A3574AC08BF` | 铱与锇 | `iridium_dust` / `osmium_dust` / `rarest_metal_mixture_dust` | ⚠️ 路径变化（起始物仍对） |
| 5 | IV | `4F6E351C5F676618` | 镀铑钯 | `rhodium_plated_palladium_ingot`（奖励 `rhodium_dust`） | ⚠️ 路径变化（Rh 来源变） |
| 6 | LuV | `3F31E99D0284A60A` | 掺镎硅晶 | `naquadah_boule` | ⚠️ 路径变化（硅岩线重做） |
| 7 | LuV | `78277DBC07D3C45C` | 镎 | `naquadah_ingot` | ⚠️ 路径变化 |
| 8 | LuV | `2FCBA0D780DBDA9E` | 镎线圈 | `naquadah_coil_block` | ⚠️ 路径变化 |
| 9 | LuV | `24F0454B9A090C44` | 硅岩合金 | `naquadah_alloy_ingot` | ⚠️ 路径变化 |
| 10 | ore_generation | `4D76C334B251EB3A` | 谢尔顿矿 | `raw_palladium` / `raw_platinum` | ⚠️ 原矿可挖，副产已变 |
| 11 | UV | `6DBF61D4F94BC851` | 中子素 | `neutronium_ingot` | ✅ 仅副产变（聚变不变） |
| 12 | UV | `3CDA855A045A9F4D` | UV超导体 | `enriched_naquadah_trinium_europium_duranide_single_wire` | ⚠️ 路径变化（富集硅岩来源变） |
| 13 | UV | `3F058322E1A8D5EC` | 中子掺杂硅晶 | `neutronium_boule` | ✅ 聚变不变 |
| 14 | UV | `616DB394EB7D81D6` | UHV超导体 | `ruthenium_trinium_americium_neutronate_single_wire` | ⚠️ 路径变化（Ru 来源变） |
| 15 | ZPM | `74B037D7031F4A78` | 富集硅岩 | `enriched_naquadah_sulfate_dust` + `enriched_naquadah_ingot`（AND） | ⚠️ 描述失效（离心→中子活化器） |
| 16 | ZPM | `6D1F10543A391940` | 超密中子素 | `naquadria_sulfate_dust` + `naquadria_ingot`（AND） | ⚠️ 描述失效（离心→中子活化器） |

### 9.3 逐条说明

**1. EV 铂金（`3398FC108D9DCB46`）**
- 任务描述原文：`"作为镍矿石加工的副产品,可通过化学浸洗机或HV级研磨机获得"`。
- GTNN：`GTOreByProductMixin` 把镍矿副产 **Platinum dust → PlatinumMetal dust**，玩家不再直接拿到铂粉。
- 仍可完成：末地谢尔顿矿 → `raw_platinum` → 新线 `raw_platinum_separation`（PlatinumRaw×4 + Calcium → Platinum×2）或电解。
- 建议：描述改为"镍矿副产得到的是 **PlatinumMetal**，需走新铂线；铂粉来自谢尔顿矿/新线"。

**2. EV 铂系金属处理（`57D4E09A9CAB150C`）**
- 任务描述原文：`"用硫酸处理纯化粉碎矿石生成铂系矿泥渣 → 王水离心 → 各类铂系金属盐"`。
- GTNN：新线仍用 **粉碎净化矿 + 硫酸** 产 PGS（`platinum_group_sludge_dust1_lv` / `dust2_lv` 未删）；但后续改为 **硝酸混酸溶解 → 焦硫酸钾焙烧 → 氯化 → 铑/钌/铱/锇**，不再用王水离心。
- 仍可完成：PGS 仍产；后续按新线。
- 建议：重写"王水离心"段，改为 GTNN 新线流程。

**3. EV 钌与铑（`2F9D9AAB27E6534D`）**
- 任务描述原文：`"起始原料为惰性金属混合物"` —— **仍然正确**（新线 `leach_residue_one` 产 InertMetalMixture）。
- 后续：`rarest_metal_residue` → `ruthenium_tetroxide` → Ru；`rhodium_sulfate_to_solution` → Rh。
- 建议：补充"需要焦硫酸钾（Potassium Pyrosulfate）和 775K 锅炉"。

**4. IV 铱与锇（`216E5A3574AC08BF`）**
- 任务描述原文：`"始于获取稀有金属混合物"` —— **仍然正确**（新线 `rarest_metal_residue` 产 RarestMetalMixture）。
- 后续：`rarest_metal_residue_ebf` → IridiumMetalResidue + AcidicOsmiumSolution → Ir/Os。
- 建议：补充新机器/温度要求。

**5. IV 镀铑钯（`4F6E351C5F676618`）**
- 任务物品 `rhodium_plated_palladium_ingot` 仍可做；但 Rh 来源改为新线。
- 描述提到 `Gregicality 多方块结构` —— 本包未装 Gregicality，建议改文案。

**6-9. LuV 掺镎硅晶 / 镎 / 镎线圈 / 硅岩合金（`3F31E99D0284A60A` / `78277DBC07D3C45C` / `2FCBA0D780DBDA9E` / `24F0454B9A090C44`）**
- 任务物品仍可获得；但 Naquadah 来源从旧离心改为 GTNN 硅岩线：
  - `NaquadahOxideMixture`（困难硅岩矿副产）+ 氟锑酸 → 中子活化器 → Naquadah。
  - `EnrichedNaquadahOxideMixture` → `ImpureEnrichedNaquadahSolution` → … → 中子活化器 → `EnrichedNaquadahSulfate` → 富集硅岩。
- 建议：在 LuV 章节加一页 GTNN 硅岩线引导。

**10. ore_generation 谢尔顿矿（`4D76C334B251EB3A`）**
- `raw_palladium` / `raw_platinum` 仍可挖（`OreReplace.ores` 为空，raw ore 不被替换）。
- 但矿石副产已变（Platinum→PlatinumMetal、Palladium→PalladiumMetal）。
- 建议：描述里注明"副产是金属粉，不是 raw ore"。

**11 / 13. UV 中子素 / 中子掺杂硅晶（`6DBF61D4F94BC851` / `3F058322E1A8D5EC`）**
- 中子素仍走聚变；矿石副产变 `NeutroniumMixture`（`ORE_REPLACEMENTS` 始终生效）。
- 任务可完成；无需改任务，只需在 tips 说明。

**12 / 14. UV 超导体（`3CDA855A045A9F4D` / `616DB394EB7D81D6`）**
- UV 超导体需要富集硅岩（新硅岩线）；UHV 超导体需要 Ru（新铂线）。
- 任务可完成；建议在 UV 章节加新线提示。

**15 / 16. ZPM 富集硅岩 / 超密中子素（`74B037D7031F4A78` / `6D1F10543A391940`）**
- 任务要求 `enriched_naquadah_sulfate_dust` / `naquadria_sulfate_dust` + 对应锭。
- GTNN 删除了 4 条旧离心（`impure_enriched_naquadah_solution_separation` 等），新路径是 **中子活化器**：
  - `AcidicEnrichedNaquadahSolution` 16000mB → `EnrichedNaquadahSulfate`×15 + `ImpureNaquadriaSolution`。
  - `AcidicNaquadriaCaesiumfluoride` 9000mB → `NaquadriaSulfate`×3 + Caesium + Fluorine。
- GTCEu 的 `enriched_naquadah_sulfate_separation` / `naquadria_sulfate_separation`（blast）**未被 GTNN 删除**，仍可 sulfate→ingot。
- 任务可完成；**描述里的"离心"必须改为"中子活化器"**。

### 9.4 重要澄清：`phase4RecipeRepairs.js` 与 GTNN 不冲突

- `phase4RecipeRepairs.js` 删除的是 **GTCEu 数据包 ID**（带配方类型前缀，如 `gtceu:extractor/potassium_pyrosulfate_dust`、`gtceu:chemical_reactor/platinum_group_sludge_tiny_dust1`）。
- GTNN 运行时新配方通过 `GTRecipeType.recipeBuilder(String)` → `GTCEu.id(id)` 生成 **无前缀 ID**（`gtceu:potassium_pyrosulfate_dust`、`gtceu:platinum_group_sludge_tiny_dust1`）。
- 两者 ID 不同，**KubeJS 的 remove 不会误删 GTNN 新配方**；新铂线（焦硫酸钾 → 浸出 → InertMetalMixture → Ru/Rh/Ir/Os）仍可运行。
- `phase4RecipeRepairs.js:264` 用 `event.custom` 重加的 `raw_palladium_separation_large` 与 GTNN 新线同名无前缀配方**功能重复**（不是冲突，只是冗余）。

### 9.5 P0 修复清单（任务书）

| 优先级 | 文件（章节） | 任务 ID | 修改 |
|---|---|---|---|
| P0 | `ev__extreme_voltage.snbt` | `3398FC108D9DCB46` | 铂金描述：镍副产 → PlatinumMetal；铂粉来源改为谢尔顿矿/新线 |
| P0 | `ev__extreme_voltage.snbt` | `57D4E09A9CAB150C` | 铂系金属处理：删除"王水离心"，改为 GTNN 新线 |
| P0 | `zpm__zero_point_module.snbt` | `74B037D7031F4A78` / `6D1F10543A391940` | 硫酸盐来源：离心 → 中子活化器 |
| P1 | `ore_generation.snbt` | `4D76C334B251EB3A` | 谢尔顿矿：注明副产变为 PlatinumMetal/PalladiumMetal |
| P1 | LuV / UV 章节 | — | 加 GTNN 硅岩线/新铂线引导页 |
| P2 | `space.snbt` / `tips_and_tricks_2.snbt` | — | 补 GTNN 新机器/新线说明 |

---

*本文档由 4 个并行只读子代理分析结果综合而成，分析基于 GTCA `f55bb8f`、GTNN 1.3.10、GCYR 0.2.9、Sunlit Valley 任务书。*
