# GTCA 玩法分析文档

> **分析对象**：`mordgren/GTCA` @ commit `f55bb8f`（WaterLine-GTCA tip）
> **版本**：2.3.0 ｜ **依赖**：GregTech Modern 7.5.3 / Minecraft 1.20.1 / Forge 47.3.0
> **分析日期**：2026-11-12
> **路径约定**：除特别说明外，路径均相对 `H:\MinecraftMods\GTCA\`

---

## 目录

1. [概述](#1-概述)
2. [材料系统](#2-材料系统)
3. [机器系统](#3-机器系统)
4. [配方与流程](#4-配方与流程)
5. [世界生成与矿石](#5-世界生成与矿石)
6. [集成与终局玩法](#6-集成与终局玩法)
7. [整体游戏流程](#7-整体游戏流程)
8. [已知缺口与注意事项](#8-已知缺口与注意事项)

---

## 1. 概述

GTCA（GT Community Additions）是一个 GregTech Modern 大型 addon，在 GTCEu 的「电力-材料-化工-电路」四级体系上，扩展出多条互相交织的并行支线，并加入了完整的太空内容。

它的特色可以概括为 **「三轨冶金 + 六条长链 + 一个太空枢纽」**：

- **三轨冶金**：真实世界高温合金（Inconel/Incoloy/Hastelloy/Tantalloy…）、科幻金属（Adamantium/Cosmic Neutronium/Endium…）、魔法合金（Thaumium/Melodic/Stellar…）并行。
- **六条长链**：稀土（Bastnasite）分离、泡沫浮选（Froth Flotation）、8 级水净化、超临界蒸汽、聚变/等离子体、纳米/光学材料。
- **一个太空枢纽**：Space Elevator 作为无线供电与模块中枢，挂载 Space Miner / Space Pump / Space Assembler，把主产线搬到轨道上。

整体定位不是独立玩法，而是把 GregTech 的产线继续向 **高电压、高并行、太空资源** 延伸。

---

## 2. 材料系统

### 2.1 新增化学元素

来源：`src/main/java/net/mordgren/gtca/common/data/GTCAElements.java:10-15`
（GTCEu `GTElements.createAndRegister` 第一参数为质子数，质量 = 质子 + 中子；均为同人虚构元素，半衰期 -1 表示稳定。）

| 符号 | 名称 | 质子数 | 中子数 | 质量 | 位置 |
|---|---|---|---|---|---|
| Ad | Adamantium | 119 | 176 | 295 | `GTCAElements.java:10` |
| Or | Orundum | 14 | 14 | 28 | `GTCAElements.java:11` |
| Oh | Ohriharukon | 99 | 149 | 248 | `GTCAElements.java:12` |
| SpNt | Cosmic Neutronium | 43 | 48 | 91 | `GTCAElements.java:13` |
| SpPu | Space Plutonium | 101 | 45 | 146 | `GTCAElements.java:14` |
| Em | Endium | 142 | 54 | 196 | `GTCAElements.java:15` |

### 2.2 新增金属 / 合金

#### 2.2.1 元素金属（`common/data/materials/GTCAElementMetals.java`）

| 材料 | 熔点 | 形态/加工 flag | 特性 | 位置 |
|---|---|---|---|---|
| Adamantium | 933 K | ingot；gear/ring/frame/spring | 工具、rotor、fluidPipe、放射性 10、ore | `:20-33` |
| Orundum | 125000 K | ingot；bolt/frame/gear/long_rod | NO_SMELTING、ore | `:35-43` |
| Ohriharukon | 1465 K | ingot；bolt/frame/gear/long_rod | NO_SMELTING、ore | `:45-53` |
| Cosmic Neutronium | 9900 K | ingot；bolt/frame/gear/long_rod/foil/plate/round/spring/fine_wire | blast 9900 K HIGHEST/UHV、电缆 8388608 EU/t、自定义 icon、ore | `:55-66` |
| Cosmic Plutonium | 9900 K | ingot；bolt/frame/gear/long_rod/foil/plate/round | blast 9000 K HIGHEST/ZPM、ore | `:68-76` |
| Endium | 1039 K | ingot；bolt/frame/gear/long_rod/foil/plate/round | blast 9000 K HIGHEST/ZPM、ore | `:78-86` |

#### 2.2.2 合金与化合物（`common/data/materials/GTCAMetals.java`）

> 缩写：blast = `blastTemp(温度, GasTier, VA[tier], 时长)`；板=PLATE、框=FRAME、齿=GEAR、杆=ROD、螺栓=BOLT_SCREW、箔=FOIL、长杆=LONG_ROD、环=RING、弹簧=SPRING、细线=FINE_WIRE、圆=ROUND。

**高温合金族（真实世界合金）**

| 材料 | 成分 | 熔点/blast | 位置 |
|---|---|---|---|
| TM-20-Mn Alloy | W4 Mo1 Mn1 | 6100 K, HIGH, IV, 660 s | `:28-40` |
| CFNi-Alloy (CNF) | Ni5 Cr2 Fe1 | 未设 blast | `:44-57` |
| Dural | Al9 Cu2 Mg1 Mn1 | 2800 K, LOW, HV, 360 s | `:61-73` |
| Nimonic 80A | Ni8 Cr3 Co2 Ti1 Al1 | 3400 K, MID, EV, 320 s | `:77-89` |
| MolTech™ | Mo8 W2 Ti1 | 3800 K, MID, IV, 280 s | `:91-104` |
| Vitallium 2000+ | Co6 Cr3 Mo1 | 3000 K, MID, EV, 240 s | `:106-118` |
| Inconel-718 | Ni5 Cr2 Fe2 Nb2 Mo1 Ti1 Al1 | 3800 K, MID, IV, 300 s | `:120-132` |
| Incoloy-903 | Fe12 Ni10 Co8 Ti4 Mo2 Al1 | 3700 K, MID, EV, 360 s | `:134-146` |
| MAR-M200 | Nb2 Cr9 Ti2 Al5 Co10 W13 Ni18 | 4200 K, MID, EV, 380 s | `:149-161` |
| MAR-Ce-M200 | MAR-M200 + Ce1 | 5399 K, MID, EV, 380 s | `:164-182` |
| Incoloy-846 | Fe12 Ni10 Co8 Ti4 Mo2 | 3400 K, MID, EV, 360 s | `:184-194` |
| Tantalloy-60 | W2 Ta23 | 3300 K, MID, HV, 750 s | `:203-216` |
| Tantalloy-61 | Tantalloy-60 + Ti6 Y4 | 3305 K, MID, HV, 750 s | `:218-233` |
| Incoloy-020 | Fe10 Cu Cr5 Ni9 | 2900 K, MID, HV, 650 s | `:235-248` |
| Incoloy-MA323 | Fe16 Al3 Cr5 Y | 3600 K, MID, EV, 700 s | `:250-264` |
| HG-1223 | Hg3 Ba2 Ca5 Cu12 Bi6 O14 | 4900 K, HIGH, LuV, 690 s | `:266-278` |
| Incoloy DS | Fe23 Co9 Cr9 Ni9 | 2800 K, MID, HV, 700 s | `:280-292` |
| Inconel 690 | Cr Nb2 Mo2 Nichrome3 | 2800 K, MID, HV, 700 s | `:294-307` |
| Eglin Steel | Compound10 S1 Si4 C1 | 4900 K, HIGH, IV, 850 s | `:320-336` |
| Zirconium Carbide | ZrC | 4700 K, HIGH, EV, 200 s | `:339-346` |
| Hastelloy-N | Y2 Mo4 Cr2 Ti2 Ni25 | 5300 K, MID, EV, 1100 s | `:348-362` |
| Inconel-625 | Ni3 Cr7 Mo10 Invar10 Nichrome13 | 4900 K, MID, EV, 1670 s | `:365-380` |
| Zeron-182 | Cr13 Ni3 Mo2 Cu10 W2 Steel20 | 6100 K, HIGH, LuV, 2100 s | `:383-398` |
| Lafium Compound | HastelloyN4 Nq2 Sm1 W2 Ag1 Al3 Ni4 C1 | 6300 K, HIGH, LuV, 1000 s | `:400-414` |
| Trinium Naquadah | Ke5 Nq9 | 6100 K, HIGH, LuV, 900 s | `:416-429` |
| Nitinol-60 | Ti3 Ni2 | 5925 K, MID, IV, 6250 s | `:542-553` |
| Cinobite-A241 | Zeron182 16 Nq*7 Sm5 Al3 Sn2 Ti12 Osmiridium6 Hg2 | 7625 K, HIGHER, ZPM, 1850 s | `:562-567` |
| Pikyonium-64Y | Inconel792 8 EglinSteel5 Nq+4 Ce3 Sb2 Pt2 Y1 WSteel4 | 7125 K, HIGHER, ZPM, 1900 s | `:569-578` |
| Neutronex | Nq+6 Al18 Si6 Pt6 U238 2 | 6999 K, HIGHER, ZPM, 1000 s | `:581-592` |
| Duranium-X | U235 10 Pu241 8 Mo8 W8 Fe6 Cr4 Nq+4 | 8100 K, HIGHER, ZPM, 1100 s | `:594-605` |
| Berwollium | Be4 Mo2 W1 | 8100 K, HIGHER, EV, 990 s | `:607-618` |
| Adamantium Alloy | Ad5 Nq+2 La3 | 8100 K, HIGHER, LuV, 1200 s | `:620-631` |
| Artherium-Sn | AdAlloy12 Or9 Sn8 As7 Cs4 Osmiridium3 | 8100 K, HIGHER, LuV, 900 s | `:633-645` |
| Quantum Alloy | Stellite79 3 SiC1 Ga1 Am1 Pd1 Bi1 Ge1 | 9002 K, HIGHER, UV, 4900 s | `:767-780` |
| Celestial Tungsten | ✦✧✦ | 10470 K, HIGHEST, UEV, 8750 s | `:782-794` |

**魔法 / 末地冶金链**

| 材料 | 成分 | 熔点/blast | 位置 |
|---|---|---|---|
| Electrical Steel | Fe C Si | 1820 K, LOW, MV, 400 s | `:648-662` |
| Dark Steel | ElectricalSteel1 Obsidian1 | 1912 K, LOW, MV | `:664-676` |
| End Steel | Endstone1 DarkSteel1 W1 | 3400 K, MID, HV, 990 s | `:678-692` |
| Melodic Alloy | EndSteel1 Ohriharukon1 EnderEye1 | 3900 K, HIGH, EV, 1540 s | `:694-709` |
| Stellar Alloy | MelodicAlloy1 NetherStar1 Nq+1 | 7199 K, HIGHER, LuV, 2200 s | `:711-726` |
| Enriched Holmium | Nq+8 Ho2 | 6940 K, HIGHER, LuV, 2100 s | `:728-742` |
| Stellite-79 | Co7 Cr7 Mn4 Ti2 | 3500 K, HIGHER, EV, 2000 s | `:744-757` |

**其他关键单质/化合物**

| 材料 | 属性 | 位置 |
|---|---|---|
| Silicon Carbide | ingot，SiC | `:759-765` |
| Strange Crystal | gem/ore，???，板，NO_UNIFICATION | `:882-893` |
| Unknown Crystal | gem，???，板 | `:895-905` |
| Quite Certain Crystal | gem，???，板/透镜 | `:907-918` |
| Silicon Tetrachloride | SiCl4，粉/尘 | `:21-25` |
| Vinteum | 粉+锭，ore，`FeMa*` | `:812-827` |
| Thaumium | 粉+锭，ore，`FeMa` | `:829-844` |
| Mytryl | 粉+锭，ore，`SpPt2FeMa` | `:846-861` |
| Bedrockium | 粉+锭，ore，`(SiO2)26244C9` | `:863-877` |

### 2.3 新增流体 / 气体 / 等离子体 / 燃料

#### 2.3.1 燃料与蒸汽（`common/data/materials/GTCAFuels.java`）

| 材料 | 类型/温度 | 用途 | 位置 |
|---|---|---|---|
| High Pressure Steam | fluid | Steam Pressurizer 将 6400 Steam → 640 HP Steam；蒸汽轮机 64 mB → 2 Distilled Water（32 EU/t） | `:12-15` |
| E85 Fuel | fluid | 燃烧发电机燃料（2 mB，32 EU/t，90 s） | `:17-20` |
| Dymethyl Ether | gas | 燃气轮机燃料（4 mB，32 EU/t，120 s）；Methanol 在 Thermal Reactor 中经 Aluminosilicate Catalyst 制得 | `:22-25` |
| Diisononyl Phthalate | fluid，C26H42O4 | 化学发电机燃料（4 mB，32 EU/t，263 s） | `:27-32` |
| MAPP | fluid，`5(C3H4)3(C3H4)2(C3H8)(C4H10)` | 化学发电机燃料（10 mB，32 EU/t，320 s） | `:34-38` |
| Superheated Steam | gas(600 K) | 蒸汽轮机 48 mB → 4 Distilled Water（64 EU/t）；Extreme Heat Exchanger 产出 | `:40-43` |
| Super Critical Steam | gas(648 K) | SHD 蒸汽轮机 8 mB（828 EU/t）；Extreme Heat Exchanger 用岩浆/等离子体产出 | `:45-48` |

#### 2.3.2 等离子体（`common/data/materials/GTCAPlasmas.java`）

| 材料 | 温度 | 用途 | 位置 |
|---|---|---|---|
| Celestial Tungsten Plasma | 14534 K | 仅定义，未发现配方引用 | `:13-17` |
| Hydrogen Plasma | 11339 K | 聚变/等离子体发电机；Extreme Heat Exchanger 产 SC 蒸汽 | `:19-23` |
| Sulfur Plasma | 11589 K | 聚变（Al+Li）与等离子体发电机 | `:25-29` |
| Calcium Plasma | 13444 K | 聚变（Mg+O）与等离子体发电机 | `:31-35` |
| Titanium Plasma | 12333 K | 聚变（Al+F）、等离子体发电机、Extreme Heat Exchanger | `:37-41` |
| Zinc Plasma | 12649 K | 聚变（Cu+T）、等离子体发电机、Extreme Heat Exchanger | `:43-47` |

> 注意：太空采矿的 `PlasmaTier`（He/Bi/Rn/Tc/Pu-241）是另一套独立体系，见 [6.4](#64-太空-miner-玩法循环)。

#### 2.3.3 其他流体/气体（`common/data/materials/GTCAFluids.java`）

| 材料 | 类型 | 用途 | 位置 |
|---|---|---|---|
| Ender Fluid | fluid，BeK4N5 | 未发现配方引用 | `:13-21` |
| UU Matter Amplifier | fluid | UU-Matter Amplificator 用 Scrap/ScrapBox 生产；UU-Matter Fabricator 用它制 UU Matter | `:23-26` |
| Ozone | gas，O3 | 水净化第 2 级（Ozonation），空气蒸馏制得 | `:28-34` |
| Poly Aluminium Chloride | fluid，Al2(OH)3Cl3 | 水净化第 3 级（Flocculation） | `:37-43` |
| Flocculation Waste Liquid | fluid | 浮选/水净化副产物，可蒸馏回收 Al/O2/HCl | `:46-51` |
| Super Coolant | fluid | Extreme Temperature Purification Unit 冷却液 | `:53-57` |
| Sphalerite/Chalcopyrite/Nickel/Platinum/Pentlandite/Redstone/Spessartine/Grossular/Almandine/Pyrope/Monazite Froth（11 种） | fluid | 泡沫浮选线中间物 | `:59-69` |
| Spruce Oil | fluid | 浮选药剂/起泡剂 | `:70` |
| Red Mud Slurry | fluid | 浮选/赤泥处理中间物 | `:71` |
| Pahoehoe Lava | liquid(1200 K) | Extreme Heat Exchanger 原料；离心产出 Cu/Sn/Ag/P/Scheelite/Bauxite | `:73` |
| Purified Water Grade I–VIII | fluid | 8 级水净化链 | `:75-82` |

#### 2.3.4 化学链中间体（`common/data/materials/GTCAChemicals.java`）

| 材料 | 类型 | 用途 | 位置 |
|---|---|---|---|
| Aluminosilicate Catalyst | 粉 | 流化床/热反应器催化剂（DME 制备） | `:15-18` |
| Propyne / Propadiene | fluid，C3H4 | 化工中间体 | `:20-32` |
| Isononyl Alcohol | fluid，C9H19OH | 与 Phthalic Anhydride 合成 Diisononyl Phthalate | `:34-39` |
| Phthalic Anhydride | fluid，C8H4O3 | 同上 | `:41-46` |
| Oxylene / Octene | fluid，C8H10 / C8H16 | 芳烃/烯烃链中间体 | `:48-60` |
| Sodium/Potassium Ethyl Xanthate、Sodium Ethoxide | 粉 | 浮选药剂 | `:62-75` |
| Carbon Disulfide | fluid，CS2 | 生产黄原酸盐 | `:77-81` |
| Dihydrodiaminosilane | fluid，(NH2)2Si(OH)2 | 硅氮陶瓷链 | `:83-87` |
| Silamid | fluid/ingot/polymer，SiN2H2O | 高 tier PCB 板材；Nanoforge 透镜 | `:89-96` |
| Silicon Nitride | 粉，Si(NH2)2 | 硅氮陶瓷链 | `:98-103` |
| Radon Polymer | fluid/ingot/polymer，C14Os11O7Ag3? | 超高 tier PCB 板材；车制透镜 | `:105-112` |
| Sodium Aluminate | 粉，NaAlO2 | 水净化化学链 | `:114-121` |
| Aluminium Hydroxide | 粉，Al(OH)3 | 水净化化学链 | `:124-131` |

### 2.4 稀土（Bastnasite）链

`common/data/materials/BLMaterials.java` 定义了约 32 个中间体，覆盖 Ce/Nd/Sm/Tb/La 的氧化、酸浸、焙烧、氟化、草酸盐沉淀、硝酸化等步骤：

Muddy Bastnasite Rare Earth Solution、Steam Cracked Bastnasite Mud、Hexafluorosilicic Acid、Sodiumfluorosilicate、Conditioned Bastnasite Mud、Diluted Bastnasite Mud、Filtered Bastnasite Mud、Bastnasite Rare Earth Oxides、Acid Leached Rare Earth Oxides、Roasted Rare Earth Oxides、Wet Rare Earth Oxides、Cerium Oxidised Rare Earth Oxides、Bastnasite Rarer Earth Oxides、Nitrogenated Bastnasite Rarer Earth Oxides、Bastnasite Rarer Earth Oxide Suspension、Samaric Rare Earth Concentrate、Fluorinated Samaric Concentrate、Samarium Terbium Mixture、Nitrogenated Samarium Terbium Mixture、Terbium Nitrate、Samarium Residue、Cerium Dioxide、Cerium Chloride、Cerium Oxalate、Oxalate、Cerium (III) Oxide、Neodymium Rare Earth Concentrate、Lanthanium Chloride、Neodymium Oxide、Calcium Fluoride、Ammonium Nitrate、Hydrated Ammonium Nitrate Slurry。

配方见 `data/recipe/BLRecipes.java`。

### 2.5 电池与储能

| 项目 | Tier | 单块容量 (EU) | 位置 |
|---|---|---|---|
| PROTON_CELL | LuV | 4,915,200,000 × 6 = 29,491,200,000 | `common/block/GTCABatteryBlock.java:23` |
| ELECTRON_CELL | ZPM | 19,660,800,000 × 6 = 117,964,800,000 | `:24` |
| QUARK_ENTANGLEMENT | UV | 78,643,200,000 × 6 = 471,859,200,000 | `:25` |
| GRAVITON_ANOMALY | UHV | 1,024,000,000,000,000 × 6 = 6,144,000,000,000,000 | `:26` |

- 注册进 `GTCEuAPI.PSS_BATTERIES`（`common/data/GTCABlocks.java:268`）。
- 对应的可充电电池**物品**（Proton/Electron/Quark/Graviton Cell）当前被注释禁用（GTCEu 7.5.3 下 GTItems 初始化过早崩溃，`common/data/GTCAItems.java:63-94`）。
- 另有 P/N/E Capacitor、P/N/E Laser Activator、P/N/E Resistor（Tegmark Forge 结构件）。

### 2.6 其他关键材料

**纳米材料**（`common/data/GTCAItems.java`）

| 物品 | 用途 | 位置 |
|---|---|---|
| Gold / Silver / Carbon Nanites | 纳米锻造产物；PCB Factory 催化剂 | `:35-37` |
| Nanotube Spool | 仅定义，无合成配方；太空电梯研究材料 | `:147` |

**光学/晶圆/电路**（`GTCAItems.java:115-147`）

| 物品 | 位置 |
|---|---|
| Europium Doped Monocrystalyne Silicon Boule / Europium Waffle | `:117-118` |
| Nano Power IC / NPIC Wafer / PPIC Wafer / Piko Wafer IC | `:119-122` |
| Opticaly Enriched Monocrystalyne Silicon Boule / Photonically Prepared Wafer | `:123-124` |
| Optical SMD Capacitor/Diode/Inductor/Resistor/Transistor | `:128-132` |
| Accurate Optical RAM / Optical Circuit Board / Optical CPU Containment Housing / Raw Exposed Optical Chip / Optically Perfect CPU | `:137-141` |
| Optical Processor / Assembly / Supercomputer / Mainframe | `:143-146` |

**塑料/聚合物**：Silamid、Radon Polymer 作为 GTCEu 原塑料之外的超高 tier PCB 板材；Polybenzimidazole、Epoxy 等在 PCB Factory 中作为板材（T1–T3）。

**新机器外壳/玻璃**（`common/data/GTCABlocks.java`）

- 合金外壳：AEBF、Greenhouse、Dural、Vitallium、Nimonic80A、SHD、Inconel718、Tantalloy61、Comet、Cyclotron Coil、ISA Mill、FLCR I/II、Ultra Inductive、Stabilized Transmutation Core、P/N Protective、Photolithographic Framework、Radiant Naquadah Alloy、Space Elevator 系列、Purification 系列外壳、Neonite 等（`:38-156,199-251`）。
- 玻璃：Borosilicate Yttrium Thorium Glass、Reinforced Glass、Borosilicate Reinforced Iridium Glass、Neutronium Fused Glass、Omni-purpose Infinity Fused Glass（`:168-181`）。

---

## 3. 机器系统

### 3.0 关键文件

| 文件 | 作用 |
|---|---|
| `common/data/machines/GTCAMachines.java` | 机器定义总表（1559 行） |
| `common/data/machines/GTCAMachineUtils.java` | 注册工具 |
| `common/machine/multiblock/part/GTCAPartAbilities.java:7-23` | 部件能力 |
| `common/data/GTCARecipeTypes.java` | 配方类型 |

### 3.1 单方块机器（`registerSimpleMachines`）

| 名称 | 电压等级 | 功能 / 关键参数 | 位置 |
|---|---|---|---|
| UU-Matter Fabricator | EV、IV、LuV、ZPM、UV、UHV | 制造 UU-Matter；IV 级 8192 EU/t，800/1100 tick | `GTCAMachines.java:72` |
| UU-Matter Amplificator | EV、IV、LuV、ZPM、UV、UHV | Scrap/ScrapBox → UUMatterAmplifier；9 Scrap → 1 流体 | `:73` |
| Recycler | LV～UHV | 粉末 → Scrap（72.5%）；1 EU/t，46 tick | `:74` |

**专用部件机器**

| 名称 | 功能 | 位置 |
|---|---|---|
| pH Sensor Hatch | 读取中和单元 pH，输出红石 0/7/15 | `:76` |
| pH Base Dosing Hatch | 存 NaOH 粉，1 粉 +0.01 pH | `:96` |
| pH Acid Dosing Hatch | 存盐酸，10 L −0.01 pH | `:116` |
| Helium Plasma Input Hatch | 热端输入氦等离子体，128000 L | `:135` |
| Super Coolant Input Hatch | 热端输入超级冷却液，128000 L | `:153` |
| Thermal Control Hatch | 热端温度/状态红石传感器 | `:171` |

### 3.2 常规多方块机器

| 名称 | 结构尺寸 / 部件 | 等级与功能 | 位置 |
|---|---|---|---|
| Steam Pressurizer | 5×2×2；钢壳+钢管+钢化玻璃 | 6400 蒸汽 → 640 高压蒸汽；240 EU/t | `:186` |
| Advanced EBF（Volcanus） | 7×7×7；AEBF 壳≥155、钨框架、热管、进气、加热线圈 | EBF 配方；线圈温度=线圈+100×(tier−MV)；50% 加速 + 折扣 | `:212` |
| Chemical Generator（EV） | 3×3×6；Vitallium 壳、钛齿轮箱/火箱/管道 | 输出 2048 EU/t，3× 增压，氧气 1.5× | `:304` |
| Chemical Generator（IV） | 3×3×6；Inconel718 壳、钨钢齿轮箱/火箱/管道 | 输出 8192 EU/t，4× 增压，液氧 2× | `:298` |
| Green House | 5×7×5；温室壳≥42、泥土、钢化玻璃 | 种植/种树；40 EU/t | `:310` |
| Polymerizer | 5×5×3；Dural 壳≥55、HV 密封壳、钢管、层压玻璃 | 聚合反应；30-360 EU/t | `:365` |
| SHD Turbine | 4×3×3；SHD 壳/齿轮箱、转子座、能量输出 | LuV 大型涡轮；超临界蒸汽；65536 EU/t | `:394` |
| Extreme Heat Exchanger | 6×6×11；钨钢壳≥115、钨钢管、PRW 壳、强化玻璃 | 等离子体/熔岩+蒸馏水 → 超临界/高过热蒸汽；20 tick | `:449` |
| Mega Oil Cracking Unit | 13×7×9；不锈钢清洁壳≥12、线圈、层压玻璃 | 裂解；线圈节能 100−10×线圈等级 | `:486` |
| Mega LCR | 5×5×9；PTFE 惰性壳≥100、cupronickel 线圈、PTFE 管 | 大型化学反应；Batch+并行 | `:562` |
| Industrial Coke Oven | 3×3×3；Tantalloy61 壳≥9、钨钢火箱 | 煤/原木 → 焦炭、杂酚油、煤气 | `:601` |
| Thermal Reactor | 5×10×5；Nimonic80A 壳≥11、碳化钨框架、钛管、加热线圈 | 热催化剂反应；EV-ZPM，2400 tick，3500-7500K | `:627` |
| COMET Cyclotron™ | 15×3×15；Comet 壳≥112、回旋加速器线圈 | 粒子加速；30720-491520 EU/t | `:699` |
| IsaMill Grinding Machine | 7×7×3；IsaMill 壳≥40、齿轮箱、进气 | 研磨矿石 → Milled 矿粉；EV-ZPM | `:742` |
| Flotation Cell Regulator | 7×9×7；FLCR II 型壳≥44、I 型壳、管道 | 浮选分离；EV-ZPM，4800/9600 tick | `:773` |
| Tegmark® Forge | 27×7×24；P_N 保护壳、超感壳、P_N_E 电容、激光激活器、稳定聚变核心、硼硅铱玻璃、MAR_CE_M200 框架 | 质子/电子/中子按比合成 ethereal 材料；ZPM | `:807` |
| Nano Forge | 9×37×8；Radiant Naquadah 合金壳≥40、StellarAlloy 框架、进气 | 纳米团簇制造；UEV，10000-17500 tick | `:867` |
| PCB Factory MKI | 7×7×7；基础光刻框架壳、PLASTCRETE、格栅、强化玻璃、Incoloy903 框架 | UV 级电路板工厂 | `:906` |
| PCB Factory MKII | 11×11×11；加固光刻框架壳、Duranium 框架 | UHV 级 | `:912` |
| PCB Factory MKIII | 22×22×10；Radiant Proof 光刻框架壳、Radiant Naquadah 合金壳、Neutronium 框架 | UEV 级 | `:918` |

### 3.3 水纯化线（7 级）

| 名称 | 结构尺寸 / 部件 | 等级 | 状态 | 位置 |
|---|---|---|---|---|
| Clarifier Purification Unit | 11×11×10；强化无菌水植物壳、过滤壳、PTFE 管、铱框架 | Tier 1，LuV | 70% 基础成功率，活性炭过滤 20%/周期 | `:1177` |
| Ozonation Purification Unit | 9×11×5；惰性过滤壳、反应气体包容壳、硼硅钇玻璃、PTFE 管、钨钢框架 | Tier 2，LuV | 20% 基础，臭氧每翻倍 +20%，>1,024,000 L 爆炸 | `:1225` |
| Flocculation Purification Unit | 9×9×8；光滑絮凝壳、无菌水植物壳、过滤壳、Adamantium 框架 | Tier 3，ZPM | 10% 基础，PAC 每 100,000 L +10% | `:1264` |
| pH Neutralization Purification Unit | 15×7×5；惰性中和壳、稳定水植物壳、硼硅钇玻璃、NaquadahAlloy 框架 + pH 三件套 | Tier 4，ZPM | pH 目标 7.00±0.05，自动/手动投药 | `:1309` |
| Extreme Temperature Purification Unit | 23×23×15；强化无菌水植物壳、耐热氚镀壳、超导线圈、Neonite、硼硅铱玻璃 + 热端三件套 | Tier 5，UV | 加热点 10,000K，安全上限 12,500K，每热循环 +33% | `:1365` |
| High Energy Laser Purification Unit | 13×13×9；Naquadria 强化水植物壳、StellarAlloy 框架、高能紫外发射壳、Neutronium fusion 玻璃 | Tier 6 | **无配方注册** | `:1435` |
| Residual Decontamiant Degasser Purification Unit | 17×25×17；耐热氚镀壳、CelestialTungsten 框架、Omni 玻璃 | Tier 7 | **无配方注册** | `:1477` |

水线配方参数：固定周期 `20×120=2400 tick`，输出 PurifiedWaterGradeI-V（900/1000 L）。

### 3.4 太空相关机器

#### 3.4.1 Space Elevator（太空电梯，枢纽）

- 结构：**35×35×35** 巨型塔（`GTCAMachines.java:1107-1159`）。
- 部件：超高强混凝土地板、太空电梯壳、内部结构、支撑结构、Neutronium 框架、5 级电机（MK1-MK5）。
- 电机等级决定解锁模块槽：`slotsForMotorTier` = 6/12/15/18/24（`SpaceElevatorMachine.java:225-234`）。
- 实际固定模块位仅 **12 个**（`ElevatorModuleManager.java:19-32`），最大同时激活模块数为 12。
- 每 20 tick 扫描模块并分配能量；能量管理器按需比例无线输电（`ElevatorEnergyManager.java:18-62`）。
- 本身无配方，仅作为无线供电枢纽；模块必须 `enabledByElevator` 才能工作。

#### 3.4.2 太空模块（均为 1×5×2 小结构）

| 名称 | 等级 | 功能 / 关键参数 | 位置 |
|---|---|---|---|
| Space Miner MK I/II/III | LuV/ZPM/UV | 小行星采矿；23 个小行星，无人机 MK1_LV-MK10_UEV，5 级等离子体；基础 EUt 1920-122880，60-290 s，10-300 CWU | `GTCAMachines.java:927/933/939` |
| Space Pump MK I/II/III | LuV/ZPM/UV | 抽运太空流体（18 种）；每并行 32768 EU/t，并行 4/16/256，9600 tick | `:991/997/1003` |
| Space Assembler MK I/II/III | LuV/ZPM/UV | 太空组装；**当前无配方注册** | `:1043/1049/1055` |

模块无线电源参数（`ElevatorLinkedModuleMachine.java:20-237`）：默认无线电流 64 A；Space Pump 覆盖为 8/8/32 A；缓冲容量 = V[tier]×电流×100 tick。

### 3.5 发电机 / 储能设备

| 名称 | 等级 / 参数 | 位置 |
|---|---|---|
| Chemical Generator EV | 输出 2048 EU/t，3× 增压，氧气 1.5×；13 种化学燃料 | `GTCAMachines.java:304` |
| Chemical Generator IV | 输出 8192 EU/t，4× 增压，液氧 2× | `:298` |
| SHD Turbine | LuV 大型涡轮，超临界蒸汽；65536 EU/t，1 mB=103 EU | `:394` |
| Extreme Heat Exchanger | 等离子体/熔岩 → 超临界蒸汽（发电前端） | `:449` |
| Battery Block（PSS） | 4 种：Proton LuV 29.49 G EU、Electron ZPM 117.96 G EU、Quark UV 471.86 G EU、Graviton UHV 6.144 T EU | `GTCABlocks.java:185-195` |

### 3.6 其他特种机器

| 名称 | 功能 | 位置 |
|---|---|---|
| IsaMill | 原矿/碎矿 → Milled 粉，使用 NqGrindBall / TCGrindBall | `GTCAMachines.java:742` |
| Flotation Cell Regulator | Milled 粉 + 黄原酸盐 + 云杉油 → Froth | `:773` |
| Thermal Reactor | Froth → 金属粉 + 红泥浆 + 水 | `:627` |
| COMET Cyclotron | 质子/中子/电子/未知粒子/量子异常 | `:699` |
| Tegmark Forge | 以太材料合成（Adamantium、Ohriharukon、Orundum） | `:807` |
| Nano Forge | 纳米团簇（碳/银/金 Nanites），UEV 级 | `:867` |
| PCB Factory MKI-III | 电路板分级制造 | `:906-922` |
| Green House | 自动化种植/种树 | `:310` |
| Polymerizer | 聚合材料（PVA、PVC、PE、PTFE、PPS） | `:365` |
| Industrial Coke Oven | 焦炭/炭/生物质/煤气 | `:601` |
| Mega Oil Cracking Unit / Mega LCR | 并行裂解 / 并行大型化学反应 | `:486` / `:562` |
| Advanced EBF（Volcanus） | 50% 加速 EBF | `:212` |

---

## 4. 配方与流程

### 4.0 配方系统总览

**加载入口**：`common/data/GTCARecipeInit.java:20-58`，按固定顺序调用 24 个配方类 + GTNN 兼容代理：

```
AltSteam → AltFuels → ChemGenFuels → ChemicalRecipes → AlloyRecipes → PlasmaRecipes →
SilamidLine → NanoForgeRecipes → BLRecipes → GreenHouse → Polymerizer → HERecipes →
Comet → ICO → FrothLine → TMForge → PCBF → Casing → Machines → 太空采矿生成 →
SpacePump → SA(空) → WaterLine → Misc → GTNN
```

**自定义配方类型**（`GTCARecipeTypes.java:31-313`）：STEAM_PRESSURIZER、CHEMICAL_GENERATOR、GREEN_HOUSE、POLYMERIZER、EXTREME_HEAT_EXCHANGER、SHD_STEAM_TURBINE、INDUSTRIAL_COKE_OVEN、THERMAL_REACTOR、COMET_CYCLOTRON、ISAMILL、FLCR、TEGMARK_FORGE、PCB_FACTORY、NANOFORGE、SPACE_MINER/ASSEMBLER/PUMP/ELEVATOR、7 种净化单元、UU 物质机器、RECYCLER。

**条件/修饰符**：
- `GTCARecipeConditions.java:10-11` + `PCBRecipeCondition.java:28-30`：PCB 工厂按外壳 tier 8/9/10 限制配方。
- `GTCARecipeModifiers.java:17-42`：Advanced EBF 按线圈温度给 EU 折扣 + 0.5× 时长。

### 4.1 矿石处理流程（IsaMill → FLCR → Thermal Reactor）

**A. IsaMill 铣削**（`data/recipe/FrothLineRecipes.java:32-83`）

- 11 种矿石（block 或 crushed）+ 研磨球 → Milled 矿：
  - NqGrindBall（电路 10）：16 原矿 → 64 粉 / 16 碎矿 → 32 粉
  - TungstenCarbideGrindBall（电路 11）：16 原矿 → 48 粉 / 16 碎矿 → 16 粉
- 电压按矿种：sphalerite/platinum/pentlandite/spessartine/grossular/almandine=LuV，chalcopyrite/nickel/redstone=IV，pyrope=EV，monazite=ZPM。
- 研磨球制备：压缩机 → 工业 TNT 内爆压缩（`:85-110`）。

**B. FLCR 浮选**（`FrothLineRecipes.java:116-167`）

- PEX 组（nickel/platinum/spessartine/grossular/monazite）：Milled 3×64 + PotassiumEthylXanthate 16 + SpruceOil 4000 → Froth 6000，4800 s。
- SEX 组（sphalerite/chalcopyrite/pentlandite/redstone/almandine/pyrope）：Milled 4×64 + SodiumEthylXanthate 32 + SpruceOil 4000 → Froth 4000，9600 s。
- 捕收剂链（GTNN 集成/回退）：CS2 → 乙醇钠 → SEX/PEX。
- SpruceOil：云杉叶/苗/原木 → CrushedSpruce → 超热水蒸气萃取。

**C. Thermal Reactor 泡沫冶炼**（`FrothLineRecipes.java:172-323`）

- Froth 4000 + 高温（3500~7500 K）→ 金属粉 + RedMudSlurry 2000 + 水 2000，2400 s。
- 例：chalcopyrite（IV, 4500 K）→ Cu/Fe/Cd/In；sphalerite（LuV, 5500 K）→ Zn/Fe/In/Ge；platinum（LuV, 5500 K）→ Pt/Rh/Ir/Ru/Pd；monazite（ZPM, 7500 K）→ La/Lu/Eu。

**D. 伴生矿回收**：RedMudSlurry 1000 离心机（30 EUt）→ 概率 Fe/Cu/Sn/S/Ni/Pb + 水 500（`:325-334`）。

### 4.2 主要化学链

**硅/氮/硅酰胺（Silamid）**（`data/recipe/SilamidLine.java:15-43`）

```
Si + 4Cl → SiCl4 → +6NH3 → Si3N4 + NH4Cl → +H2O → Dihydrodiaminosilane + NH3 → +N2 → Silamid
```

**氡聚合物**：Radon 2160 + O2 等离子体 7500 + Ti 等离子体 100 → RadonPolymer 720（LCR，491520 EUt，`ChemicalRecipes.java:32-38`）。

**MAPP 链**（`ChemicalRecipes.java:91-112`）：Propane → Propyne（蒸馏）→ Propane+Butene → Propadiene+Cyclohexane → MAPP（LCR）。

**增塑剂链**：Octene+CO+H2 → IsononylAlcohol；Oil → Oxylene；Oxylene+O2 → PhthalicAnhydride；+ IsononylAlcohol → DiisononylPhthalate。

**稀土/氟化学**（`BLRecipes.java`）

- 制酸：Si+HF → HexafluorosilicicAcid；+Salt → Sodiumfluorosilicate+HCl（`:23-35`）。
- 氟碳铈矿主链：Bastnasite 碎矿 + HNO3 → Muddy 溶液 → 蒸汽裂解 → 调质 → 稀释 → 离心过滤 → 焙烧 → HCl 浸出 → 氧化焙烧（副产 F2）→ 水化 → 氟化 → 离心分 CeO2 → 硝化+丙酮悬浮 → 离心得 Nd 精矿/Samaric 精矿（`:41-136`）。
- Sm-Tb 链：Samaric+HF → 氟化 → Ca 还原焙烧 → Ho + Sm-Tb 混合 → 硝酸铵硝化 → +Cu → TerbiumNitrate + Sm 残渣 → 电解得 Tb（`:138-178`）。
- Ce 链：CeO2+H2+NH4Cl → CeCl3 → +Oxalate → CeOxalate → +C 焙烧 → CeIIIOxide → 电解得 Ce（`:183-212`）。
- Nd 链：Nd 精矿+HCl → LaCl+NdOxide → 电解得 La/Nd（`:218-235`）。

**塑料/聚合物**（`PolymerizerRecipes.java`）：乙烯→PE、氯乙烯→PVC、醋酸乙烯酯→PVA、四氟乙烯→PTFE、二氯苯+Na2S→PPS。

### 4.3 新材料合成路径

**纳米管/纳米点**（`NanoForgeRecipes.java`）

| 产物 | 输入 | 时长 | 等级 | 位置 |
|---|---|---|---|---|
| CarbonNanites | 碳块 8 + SoC 64 + UU 200000 + QuiteCertainCrystal 透镜 | 10000 s | UEV | `:18-24` |
| SilverNanites | 银块 8 + SoC 16 + UU 200000 + RadonPolymer 透镜 | 15000 s | UEV | `:26-32` |
| GoldNanites | 金块 8 + SoC 16 + UU 300000 + QuiteCertainCrystal 透镜 | 17500 s | UEV | `:34-40` |

- 另有一条 Assembly Line 碳纳米点路线（UV，`MiscRecipes.java:149-162`）。
- **NANOTUBE_SPOOL 无合成配方**，仅作为太空电梯研究材料（`GTCAMachinesRecipes.java:326`）。

**光学材料**（`MiscRecipes.java:179-221`）

- 下界之星 + UU 6000 → StrangeCrystal 粉 → 压板 → 刻蚀成 gem → 无瑕 → 精炼（无菌洁净室）→ +UU 144 浴 → **QuiteCertainCrystal 透镜**（UV）。
- RadonPolymer 板 → 车床 → RadonPolymer 透镜（7,864,320 EUt，`:218-221`）。
- 光学晶圆/SMD/处理器等物品已注册，但**未发现对应配方**。

**电路板（PCB Factory）**（`PCBFRecipes.java`）

- 5 类板 × 3 阶（MK I/II/III，条件 tier 8/9/10）：塑料板、进阶板、极阶板、精英板、湿件板。
- 通用输入：板材 + 两种箔 + H2SO4 + FeCl3（湿件另需 10×FeCl3 + 4×无菌培养基）；MK II 需 SilverNanites、MK III 需 GoldNanites（不消耗）。
- 产出 8~128 块，EUt 22~1,474,560。

**Tegmark Forge 粒子冶金**（`TMForgeRecipes.java:21-65`）：质子/电子/中子 + 熔融金属（W/Pd/Ti）→ Adamantium 12 / Ohriharukon 14 / Orundum 5，ZPM，stationResearch。

**Comet 回旋加速器**（`CometRecipes.java:19-99`）：H2 → 氢离子 → 质子/中子/电子/未知粒子（概率）→ Duranium+未知粒子 → QuantumAnomaly（1%，491520 EUt）→ 氢等离子体。

**UU 物质**：回收机把石粉等 → Scrap → ScrapBox → UU 放大器 → UU 物质（`MiscRecipes.java:225-252`）。

### 4.4 Waterline 配方线

固定周期 2400 ticks，输出 900/1000，失败则无产出。

| 阶段 | 机器/电压 | 输入 → 输出 | 成功率机制 | 位置 |
|---|---|---|---|---|
| T1 澄清 | Clarifier / LuV | 水 → Grade I | 基础 70%；活性炭滤网 20% 消耗 | `WaterLineRecipes.java:37-47` |
| T2 臭氧 | Ozonation / LuV | Grade I + O3 128000 → Grade II | 基础 20%，O3 每翻倍 +20%；>1,024,000 L 爆炸 | `:50-59` |
| T3 絮凝 | Flocculation / ZPM | Grade II + PAC 100000 → Grade III + 废液 | 基础 10%，每 100,000 L PAC +10% | `:62-72` |
| T4 pH 中和 | PH Neutralization / ZPM | Grade III → Grade IV | pH 目标 7.00，酸/碱投料口控制 | `:75-80` |
| T5 极端温度 | Extreme Temperature / UV | Grade IV → Grade V | 等离子体加热+冷却，每周期 +33% | `:83-88` |

配套化学（`:91-160`）：活性炭滤网（EV 组装）、铝酸钠（HV）、氢氧化铝（MV）、聚合氯化铝 PAC（EV）、絮凝废液蒸馏回收（EV）、空气蒸馏制臭氧（EV）。

> Grade VI-VIII 材料已定义但无配方；High Energy Laser / Residual Degasser 单元已注册但无配方。

### 4.5 太空 miner / pump / assembler

**Space Miner**（`common/machine/multiblock/electric/miner/data/`）

- 23 个小行星（`GTCASpaceMiningAsteroids.java:18-407`）：电路 1-23、基础 EUt 1920~122880、时长 60~290 s、模块 MK1~3、距离/规模/权重、无人机 MK1~MK10、钻头钢→中子钢、矿石配比。
- 覆盖终局材料：Adamantium、StrangeCrystal、Mytryl、Ohriharukon、Endium、CosmicNeutronium、CosmicPlutonium、Bedrockium、Vinteum、Naquadah 系列、铀/钚等。
- 配方生成（`GTCASpaceMiningRecipeGen.java:109-127`）：每小行星 × 每无人机 × 每等离子体（5 档 He/Bi/Rn/Tc/Pu241，战利品倍率 1.0~1.8，`PlasmaTier.java:11-15`）；输入 = 无人机（不消耗）+ 4 钻头 + 4 钻杆 + 等离子体；输出 raw 矿。
- EUt = 模块电压（MK1=LuV/MK2=ZPM/MK3=UV）× 电流（1/2/4 + 无人机加成，上限 16/24/32）（`:194-224`）。

**Space Pump**（`SpacePumpRecipes.java:20-38`）

- 18 种流体：原油、岩浆、汞、**硫酸**、熔铁/铅/铜/锡、重/轻油、H2、N2、O2、F2、He、Radon、蒸馏水；电路 1-17，EUt 32768，9600 s。
- 并行：MK1 ×4 / MK2 ×16 / MK3 ×256（`SpacePumpMachine.java:20,45-52`）。

**Space Assembler**：MK1/2/3 = LuV/ZPM/UV；但**配方为空**（`SpaceAssemblerRecipes.java:17-19`）。

**太空电梯**：UHV 组装线（`GTCAMachinesRecipes.java:313-329`，含 64 PIKO_WAFER、64 中子钢框架、16000 UU 物质，研究 NANOTUBE_SPOOL）。

### 4.6 各电压等级关键配方/里程碑

| 等级 | 关键内容 |
|---|---|
| LV | CNFAlloy、EglinSteelCompound、ElectricalSteel、SiliconCarbide、温室外壳、StrangeCrystal 板、ScrapBox |
| MV | Dural、DarkSteel、氢氧化铝、絮凝水线 T1 化学 |
| HV | Incoloy846、Tantalloy60/61、Incoloy020/DS、Inconel690、氟硅酸钠、铝酸钠、StrangeCrystal 刻蚀、SHD 外壳 |
| EV | Nimonic80A、Moltech、Vitallium、Incoloy903、HeavyMetalMixture、MAR_M200、Stellite79、Berwollium；温室/聚合器/热反应釜/焦炉；浮选处理 |
| IV | IsaMill/FLCR 控制器（LuV 研究）、黄铜/镍/红石浮选、Comet 控制器、Advanced EBF |
| LuV | 高品位浮选、SHD 汽轮机、水线 T1-T2、 IsaMill/FLCR 控制器的研究门槛 |
| ZPM | MAR_CE_M200（7100 K）、monazite 浮选、水线 T3-T4、Tegmark Forge 配方、PCB MKI 研究、太空 MK2 模块 |
| UV | NanoForge、PCB MKI/MKII、水线 T5、太空 MK3 模块 |
| UHV | PCB MKIII、Tegmark Forge 控制器、太空电梯、Graviton 电池 |
| UEV | NanoForge 配方、CarbonNanites、CelestialTungsten、MK10 无人机 |

---

## 5. 世界生成与矿石

### 5.1 新增矿石

**矿脉矿石（5 种，均 `ore(2,1)`）**

| 名称 | 成分 / 提炼产物 | 伴生 | 位置 |
|---|---|---|---|
| Red Zircon | ZrSiO4 = Zirconium + SiliconDioxide + Oxygen | Zirconium（washedIn SodiumPersulfate） | `GTCAMetals.java:450-465`；`MaterialFlagAddition.java:13-15` |
| Green Fuchsite | KAl3Si3O10(OH)2 | Aluminium | `GTCAMetals.java:468-483`；`MaterialFlagAddition.java:21-23` |
| Fayalite | Fe2SiO4 | Iron | `GTCAMetals.java:486-501`；`MaterialFlagAddition.java:25-27` |
| Red Fuchsite | KCr3Si3O10(OH)2 | Chromium | `GTCAMetals.java:505-520`；`MaterialFlagAddition.java:17-19` |
| Germanite | (ZnFe)2GeS4 | Zinc | `GTCAMetals.java:522-535`；`MaterialFlagAddition.java:29-31` |

**带 ore 属性的自定义材料（11 种，无独立矿脉，用于太空采矿）**：Adamantium、Orundum、Ohriharukon、CosmicNeutronium、CosmicPlutonium、Endium、Vinteum、Thaumium、Mytryl、Bedrockium、StrangeCrystal。

**给 gtceu 原版材料补 `OreProperty`（25 种）**（`GTMaterialAdjustments.java:15-39`）：Arsenic、Bismuth、Gallium、Iridium、NetherStar、NaquadahEnriched、Naquadria、Tungsten、Titanium、Uranium238/235、Plutonium241、Chromium、Osmium、Tellurium、Barium、Antimony、Rutile、Magnesium、Manganese、Phosphate、Neutronium、Thulium、Tantalum、Lutetium。

**铣削矿石中间产物（11 种）**：milled_sphalerite、milled_chalcopyrite、milled_nickel、milled_platinum、milled_pentlandite、milled_redstone、milled_spessartine、milled_grossular、milled_almandine、milled_pyrope、milled_monazite（`GTCAItems.java:46-56`）。

### 5.2 矿脉生成参数

注册方式：`GTCAOres.create()` 调用 `GTOres.create()`（`GTCAOres.java:48-50`），矿脉 ID 为 `gtceu:zirconium_vein` / `gtceu:germanite_vein`。

**ZIRCONIUM_VEIN**（`GTCAOres.java:19-31`）

- 维度/层：末地 ENDSTONE 层，`BiomeTags.IS_END`
- 高度：20–60；cluster 30–40；密度 0.75；权重 15
- 岩块：RedFuchsite（w2, y25-60）、RedZircon（w2, y20-45）、Fayalite（w1, y30-60）、GreenFuchsite（w2, y25-55）
- indicator：RedZircon，placement=ABOVE

**GERMANITE_VEIN**（`GTCAOres.java:33-44`）

- 维度/层：下界 NETHERRACK 层，`BiomeTags.IS_NETHER`
- 高度：10–40；cluster 30–40；密度 0.75；权重 12
- 岩块：Germanite（w3, y25-55）、Sphalerite（w1, y20-45）、YellowLimonite（w1, y15-35）
- indicator：Germanite，placement=ABOVE

### 5.3 铣削矿石系统

流程：**原矿/碎矿 → IsaMill 铣削 → milled ore → FLCR 浮选 → froth 流体 → 热反应堆分解 → 粉尘 + RedMudSlurry → 离心回收**。

1. 输入标签：`forge:ores/<name>` 与 `forge:crushed_ores/<name>`。
2. IsaMill 铣削 4 条配方/种（见 [4.1](#41-矿石处理流程isamill--flcr--thermal-reactor)）。
3. FLCR 浮选 2 组（PEX/SEX）。
4. Thermal Reactor 分解 Froth。
5. RedMudSlurry 离心回收。

### 5.4 与 gtceu 原版矿产生成的关系

- **纯新增，不覆盖/不删除**：`GTCAOres` 只调用 `GTOres.create()`，无 `removeVein`，未改动 gtceu 既有矿脉。
- 矿脉注册为 `gtceu:zirconium_vein` / `gtceu:germanite_vein`，gtceu 自带矿脉表中无同名项。
- 复用 gtceu 基础设施（`WorldGenLayers`、`BiomeTags`、`SurfaceIndicatorGenerator`、`DikeVeinGenerator`）。
- 铣削线完全依赖 gtceu 矿石标签，不新增原矿种类。
- 世界生成完全由代码注册（`GTCAAddon.java:63-65`），仓库内没有 worldgen JSON 或矿石标签文件。

---

## 6. 集成与终局玩法

### 6.1 新增的 GTCEu 材料标志 / 工具 / 装备

- **6 个新元素**：Ad/Or/Oh/SpNt/SpPu/Em。
- **给已有 GTCEu 材料补标志**（`GTMaterialAdjustments.java`）：25 种材料补 OreProperty；Zirconium/Terbium/Technetium/Tellurium/Thulium 补 dust；Holmium/Germanium/Gadolinium/Tellurium/Thulium 补 ingot；Naquadah 补 ToolProperty。
- **工具材料（6 种）**：Adamantium、MAR_Ce_M200、ElectricalSteel、EndSteel、MelodicAlloy、StellarAlloy（未发现盔甲）。
- **4 级 PSS 电池块** + 4 个空电池壳 + 10 个采矿无人机（LV→UEV）。

### 6.2 创造标签页

- 仅 **1 个**标签页：`gtca:main`，标题 "GT Community Additions"，图标下界之星（`GTCACreativeModTab.java:12-17`）。
- 所有物品/方块/机器都注册到这一个页签。

### 6.3 太空电梯玩法循环

**建造**

- 控制器：`MultiblockMachineDefinition SPACE_ELEVATOR`，`GTCAMachines.java:1095-1175`。
- 结构：35 层 × 35×35 巨型塔。
- 关键方块：Ultra High Strength Concrete Floor（基底）、Space Elevator Base Casing、Motor MK1–MK5、Support Structure、Internal Structure、Neutronium frame、控制器。
- 控制器配方为 UHV 级装配线：64 Neutronium frame、16 UV 场发生器、16 UHV 电路、64 PIKO wafer、UU-Matter 16000 mB 等（`GTCAMachinesRecipes.java:313-329`）。

**激活**

- **没有真正的“发射”动作**。电梯本身不发射任何东西，也没有 `SPACE_ELEVATOR` 配方。
- 它只是一个 **无线供电中枢**：形成结构后给挂在塔身上的模块供电、并按槽位开关模块。
- 视觉上有一根光束和旋转的梭机（`SpaceElevatorRenderer.java:113-144`）。

**模块系统**

- 电机等级 = 结构内所有电机方块的 **最低等级**；无电机则 MK1。
- 槽位数量由电机等级决定：MK1→6、MK2→12、MK3→15、MK4→18、MK5→24。
- 但 **物理槽位只有 12 个**，所以 MK3 及以上的 15/18/24 槽位实际用不满，最多同时激活 12 个模块。
- 槽位是与电梯控制器 **同一高度** 的 12 个固定水平偏移，需要玩家在塔身中部搭平台放模块。
- 扫描：结构形成时全扫一次，之后每 20 tick（1 秒）重扫。
- 启用顺序：先全部禁用，再按 valid 顺序启用前 N 个；结构失效时全部禁用。

**能量循环**

- 模块使用 **无线接收容器**，无任何面输入/输出，只能由电梯供电。
- 电梯每 tick 把自身存储按各模块缺口比例分配。
- 模块缓冲 = 最大功率 × 100 tick。

### 6.4 太空 Miner 玩法循环

**小行星注册表**：`GTCASpaceMiningAsteroids.java:13-410` 共 23 颗小行星：

| circuit | 小行星 | 主要产物 |
|---|---|---|
| 1 | coal | 煤 |
| 2 | salt | 盐 |
| 3 | iron | 铁 |
| 4 | copper | 铜 |
| 5 | lead | 铅 |
| 6 | adamantium | Adamantium、Bi/Sb/Ga/Li |
| 7 | casserite | 锡 |
| 8 | aluminium | 铝 |
| 9 | aluminium_monazite | 铝+共生 |
| 10 | nickel | 镍 |
| 11 | magnesium | 镁 |
| 12 | lapis | 青金石 |
| 13 | cobalt_iridium | 钴/铱 |
| 14 | ruby | Vinteum、宝石、NetherStar |
| 15 | tellurium | 碲 |
| 16 | phosphate | 磷 |
| 17 | naquadah | 硅岩 |
| 18 | tungsten | 钨 |
| 19 | uranium | 铀 |
| 20 | mystery | StrangeCrystal、Mytryl、Ohriharukon、Endium |
| 21 | chrome | 铬 |
| 22 | platinum | 铂 |
| 23 | spneutron | CosmicNeutronium、CosmicPlutonium、Neutronium、Bedrockium |

**配方生成**：对每颗小行星 × 10 个无人机等级 × 5 个等离子等级生成配方。

- 输入：1 个无人机（`notConsumable`，催化剂）+ 4 个钻头 + 4 个长杆 + 等离子流体。
- 输出：raw 矿，数量区间由 `sizeStacks × 64 × share × plasma.lootMultiplier` 决定。

**无人机 / 钻头等级**：

- 无人机 10 级：MK1_LV … MK10_UEV。
- 无人机决定钻头等级：MK1/2→Steel，MK3/4→Titanium，MK5/6→TungstenSteel，MK7/8→Naquadah，MK9→NaquadahAlloy，MK10→Neutronium。
- 钻头/长杆每次消耗 4+4。

**产出 / 时长 / 功耗公式**：

- EUt：电压按模块 MK（LuV/ZPM/UV），基础电流 1/2/4，每高一级无人机 +1A，上限 16/24/32A。
- 时长：基础时长 × `sqrt(baselineDrone / drone)`，无人机越高越快。
- 堆数：基础 + `(2^delta − 1)` 堆，无人机越高产出越多。
- 等离子 5 档：He(×1.0, 800 mB)、Bi(×1.2, 650)、Rn(×1.4, 500)、Tc(×1.6, 350)、Pu241(×1.8, 250)。
- 需要 CWU/t（`minCWU`），模块必须带计算数据接收器，且 `requiresComputation()=true`。

**机器等级与“返回”**：

- Space Miner 只有 MK I/II/III = LuV/ZPM/UV；配方 `REQUIRED_MODULE_MK` 超过当前 MK 会被取消。
- **没有“返回”机制**：无人机是 `notConsumable` 催化剂，不会消耗也不会“飞回来”；矿石直接进物品输出总线。
- 所谓循环就是「插无人机 → 塞 4 钻头 + 4 长杆 → 通等离子 → 选 circuit → 等产出」。

### 6.5 配置项

`src/main/java/net/mordgren/gtca/config/ConfigHandler.java:7-24`

- **没有任何生效的开关**。整个类只有一个被注释掉的 `enableBastnasiteLine`（`:20-23`）。
- 配置用 `dev.toma.configuration`（YAML），但当前版本无实际可配置项。

### 6.6 与其他 mod 的联动

**GTNN（可选，compileOnly）**

- 检测：`GTCA.java:39` `GTNNINT = ModList.get().isLoaded("gtnn")`。
- 分支：`GTCARecipeInit.java:52-57`。GTNN 存在时走 `GTNNIntProxy.init`，否则走 `fallbackinit`。
- 4 个类：AltFuelsGTNN（E85、DymethylEther）、ChemicalRecipesGTNN（CS2、黄原酸盐、乙醇钠）、MiscRecipesGTNN（CrushedSpruce、SpruceOil）、BLRecipesGTNN（Oxalate、硝酸铵）。
- 回退配方用 GTCEu 的 `CHEMICAL_RECIPES` / `LARGE_CHEMICAL_RECIPES`。

**KubeJS**

- 仅通过 GTCEu addon 的 `registerRecipeKeys(KJSRecipeKeyEvent)` 暴露配方键，但**实现为空**（`GTCAAddon.java:58-60`）。仓库内没有 `kubejs/` 目录或 `.js` 脚本。

**EMI / JEI / REI**

- 无自定义插件；仅语言文件里提示玩家去 EMI/REI/JEI 查看。
- `GTCASpaceMinerJeiHide.java` 是空类，原本打算隐藏/定制 miner 配方显示，但未实现。

---

## 7. 整体游戏流程

### 前期（LV-MV）

- 温室（水+树苗/种子/肥料）与工业焦炉（原木/煤 → 焦炭、杂酚油、煤气、木炭）建立基础资源。
- 熔炼 CNFAlloy、Dural、ElectricalSteel、DarkSteel。
- 化学发电机和高压蒸汽过渡发电。

### 中期（HV-EV）

- 建聚合器产 PE/PVC/PTFE/PPS。
- 开启氟碳铈矿稀土线（BLRecipes）与 MAPP/增塑剂化学。
- 用 IsaMill + FLCR 浮选做矿粉富集与伴生回收。
- Advanced EBF 提供高温；Comet 回旋加速器开始产质子/电子/中子/量子异常。
- 回收机 → UU 物质。

### 后期（IV-LuV-ZPM）

- 水线 T1-T4 提供高纯水质。
- Tegmark Forge 用粒子合成 Adamantium/Ohriharukon/Orundum。
- MAR_CE_M200 支撑 IV 级机器。
- PCB 工厂 MKI/MKII 逐级解锁电路板。
- 太空矿工/泵 MK1（LuV）开始采小行星、供硫酸/H2/O2/金属熔体。

### 终局（UV-UHV-UEV）

- 太空电梯（UHV）解锁模块槽，Space Miner/Pump MK2-MK3（ZPM/UV）全速运行，获取 CosmicNeutronium、Bedrockium、StrangeCrystal、Mytryl 等。
- NanoForge（UV 机器、UEV 配方）产碳/银/金纳米点。
- PCB MKIII（UHV）与湿件板支撑顶级电路。
- 水线 T5 与 Graviton 电池收尾。
- 太空装配器（MK1-3）与部分光学晶圆/电池配方目前为空或未启用，属于预留内容。

---

## 8. 已知缺口与注意事项

以下缺口基于 commit `f55bb8f`（2.3.0）：

1. **太空模块控制器与 10 种无人机在仓库内没有任何合成配方**（`GTCAMachinesRecipes.java` 无对应条目），只能靠创造模式/外部 KubeJS 获取。
2. **Space Assembler 的配方生成器是空的**（`SpaceAssemblerRecipes.java:17-19`）；`SpaceAssemblerRecipeBuilder` 只是预留工具。
3. **太空电梯没有配方**（纯供电枢纽），但它的控制器配方存在。
4. **调试残留配方**：`MiscRecipes.java:267-270`（space_pump "test"）和 `CometRecipes.java:95-99`（space_miner "ha"，1 个 HydrogenIon → 1024 GoldNanites）。
5. **`SpaceMiningTargets.java`（6 个“目标卡”）是死代码**，未被任何物品/配方引用。
6. **模块槽位 12 个 vs 电机 MK3-5 的 15/18/24 槽位不匹配**，MK3 以上电机实际无收益。
7. **太空模块/无人机的提示 key 在 `en_us.json` 中缺失**，实际会显示未翻译文本。
8. **电池物品（Proton/Electron/Quark/Graviton Cell）合成配方全部被注释禁用**（GTCEu 7.5.3 兼容问题）。
9. **光学晶圆/SMD/处理器等物品已注册但无对应配方**。
10. **水线 T6/T7 机器已注册但无配方**；Grade VI-VIII 材料已定义但无配方。
11. **NANOTUBE_SPOOL 无合成配方**，仅作为太空电梯研究材料。
12. **FLCR 表中 almandine 用 IV、monazite 用 LuV，与 IsaMill 表的 LuV/ZPM 不一致**（可能是 bug）。

---

## 9. 对 modpack 的兼容性提示

- GTCA 2.3.0 依赖 gtceu 7.5.3，与 `Society Sunlit Valley` 的 `gtceu-1.20.1-7.5.3.jar` 完全匹配。
- 运行依赖（registrate/configuration/mixinextras/ldlib）由 gtceu 内嵌或 modpack 提供，使用 **slim jar** 即可。
- 版本从 2.2.0 → 2.3.0 会有配方/方块变动，若 modpack 的 KubeJS 脚本引用了 GTCA 配方，需要核对。
- 太空内容需要 UHV 级装配线（太空电梯控制器）才能启动，属于终局内容。

---

*文档由 5 个并行只读子代理分析结果综合而成，分析基于 `f55bb8f`。*
