# Starlight Arcana — 铁魔法附属骨架

面向 **Minecraft 1.20.1 + Forge 47.x**，依赖 **Iron's Spells 'n Spellbooks 3.16.x**。

```
starlight-arcana/
├─ build.gradle / settings.gradle / gradle.properties
├─ src/main/java/com/starlightarcana/
│  ├─ StarlightArcana.java            模组入口，挂 DeferredRegister
│  ├─ registry/ModAttributes.java     星辉法术强度 / 抗性 两个属性
│  ├─ registry/ModSchools.java        星辉学派（SchoolType）
│  ├─ registry/ModSpells.java         法术注册表
│  └─ spell/StarlightBoltSpell.java   星辉之矢（LONG，射线贯穿）
│     spell/AstralVeilSpell.java      星界之帷（INSTANT，自身增益）
├─ src/main/resources/
│  ├─ META-INF/mods.toml
│  ├─ pack.mcmeta
│  ├─ assets/starlight_arcana/lang/{en_us,zh_cn}.json
│  ├─ assets/starlight_arcana/textures/gui/spell_icons/*.png
│  └─ data/starlight_arcana/tags/items/starlight_focus.json
└─ tools/make_icons.py                图标生成脚本（可改配色/形状重出）
```

## 这份骨架的可信度

依赖声明和全部 API 调用点，是我把 `irons_spellbooks-1.20.1-3.16.4-api.jar` 下载下来、
用 `javap` 反编译逐个核对过的，不是照文档猜的。已确认的：

| 事实 | 来源 |
|---|---|
| `SpellRegistry.SPELL_REGISTRY_KEY` 是 `ResourceKey<Registry<AbstractSpell>>` | `javap -p SpellRegistry` |
| `AbstractSpell` 抽象方法：`getSpellResource()`、`getDefaultConfig()`、`getCastType()` | `javap -p AbstractSpell` |
| `onCast(Level, int, LivingEntity, CastSource, MagicData)` | 同上 |
| 法力/吟唱由 protected 字段 `baseManaCost`、`manaCostPerLevel`、`baseSpellPower`、`spellPowerPerLevel`、`castTime` 驱动（在子类构造器里赋值） | `javap -c getManaCost` / `<init>` |
| `DefaultConfig` 只有 `setMinRarity / setSchoolResource / setMaxLevel / setCooldownSeconds / setAllowCrafting / setDeprecated`，`build()` 会校验 | `javap -p DefaultConfig` |
| `SchoolType` 有 7 参构造：`(id, focus tag, 显示名, 强度属性, 抗性属性, 施法音效, 伤害类型)` | `javap -p SchoolType` |
| 原版学派共 9 个：fire/ice/lightning/holy/ender/blood/evocation/nature/eldritch | `SchoolRegistry` |
| 法术图标路径格式 `textures/gui/spell_icons/%s.png` | `AbstractSpell` 常量池 |
| `MagicRangedAttribute(String, double, double, double)` | `javap -p MagicRangedAttribute` |
| 依赖坐标 `io.redspace:irons_spellbooks:<ver>:api` + `io.redspace:irons_lib:<ver>`，仓库 `https://code.redspace.io/releases` | 官方 <https://iron.wiki/developers/> 与 maven 元数据 |

**还没验证的**（我没有在这台机器上编译过，见下面「为什么）：

1. **一次都没编译过。** 本机没有 JDK 17（只有 21 和 25）、没有 Gradle，而且这台机器连不上 `maven.minecraftforge.net` 和 `repo1.maven.org`。
2. 图标按 32×32 出图。铁魔法图标在素材包里的真实尺寸我没能确认（完整 jar 还在下载），若游戏里显示模糊/裁切，把 `tools/make_icons.py` 里 `SIZE` 改成 16 重跑即可。
3. 法术还没接掉落表、职业技能树、图鉴解锁，所以默认只能从创造模式/指令拿到。
4. `irons_spells_range=[3.15.0,)` 是我设的底线，没逐版本验证过兼容性。

## 编译状态（2026-12-04，GitHub Actions）

**`compileJava` 已通过。** 5 个法术、法杖、渲染器、粒子全部编译无误，只有两条 API 弃用提醒
（`ISpellContainer.addSpell` 的 4 参数版本，已改用可变容器的 3 参数版本）。

第一次 CI 卡在 `processResources`：`mods.toml` 里写了老式占位符 `${file.jarVersion}`，
新版模板引擎里没有 `file` 这个键。已改成 `${mod_version}`。

> 顺带确认：本机那个 `ReadOnlyFileSystemException` 是**这台机器独有的**问题。
> 同一个工程在 GitHub 的 Ubuntu 机器上一次跑通了 MCP/AT 全流程。

## 编译排错记录（2026-12-04）

两个已经查明的坑，记下来免得重复踩：

**1. 并行会让 ForgeGradle 死锁**

现象：`Setting up MCP environment` 之后卡在 `listLibraries`，CPU 归零、不报错、不结束。
原因：`org.gradle.parallel=true` + 24 个 worker lease 在 MCP 步骤里互相等。
解法：**关并行、限制 worker 数**。

```bash
gradle build --no-parallel --max-workers=2
```

（`gradle.properties` 里应设 `org.gradle.parallel=false`）

**2. AccessTransformer 报 `ReadOnlyFileSystemException`**

现象：

```
[main/WARN]: Found existing output jar ..._mapped_official_1.20.1.jar, overwriting
Exception in thread "main" java.nio.file.ReadOnlyFileSystemException
        at jdk.zipfs/jdk.nio.zipfs.ZipFileSystem.checkWritable
        at net.minecraftforge.accesstransformer.TransformerProcessor.lambda$processJar$3
```

之后 `compileJava` 报 `Could not find net.minecraftforge:forge:..._mapped_official_1.20.1`，
因为 AT 没生成出 mapped jar（只留下一个 22 字节的空 zip）。

已排除：不是沙箱（完全权限下同样）、不是网络（离线同样）、不是文件只读属性、
不是 JDK 版本（17.0.8 / 17.0.21 / 21 全一样）、不是项目路径（D:\ 和 C:\Temp 一样）。

**决定性证据**：新建一个只有 6 行的空 ForgeGradle 工程（`../fg-test`，无任何 mod 代码），
编译同样报这个错。所以**不是本项目的代码或配置问题，是这台机器的环境问题**——
ForgeGradle 的 AccessTransformer 在这台机器上无法写 jar。

换一台普通的 Windows 电脑大概率正常。这是目前唯一没排掉的结论。

## 发布相关（v0.5）

| 内容 | 位置 | 说明 |
|---|---|---|
| 模组图标 | `src/main/resources/logo.png` | 128×128，`mods.toml` 里 `logoFile` 指向它 |
| 合成配方 | `data/starlight_arcana/recipes/starlight_staff.json` | 紫水晶碎片 ×2 + 木棍 ×2，斜向摆 |
| 配方解锁 | `data/starlight_arcana/advancements/recipes/starlight_staff.json` | 拿到紫水晶碎片后自动进配方书 |
| 成就根节点 | `data/starlight_arcana/advancements/root.json` | 紫水晶方块背景，进游戏自动点亮 |
| 成就「执星为杖」| `.../advancements/get_staff.json` | 获得法杖时弹出，`goal` 帧 |
| 更新日志 | `CHANGELOG.md` | 0.1 → 0.4 全部记录 |

**发布前还缺的**（要上架 CurseForge / Modrinth 才算齐）：

- 400×400 的项目封面图（现在只有 128 的模组图标）
- `LICENSE` 文件（`gradle.properties` 里写的 MIT，但没放正文）
- 依赖声明：`irons_spellbooks` 必装、`irons_lib` 必装（`mods.toml` 里已经写了前者，后者要不要写死看情况）
- 一张游戏内截图（这个只能等你跑起来）
- 版本号：现在是 `0.1.0`，代码写到 0.5 的程度了，发布前改成 `0.5.0`

## 星辉法杖（v0.4）

![法杖](tools/out/staff_preview.png)

`starlight_staff` — 学派专属施法媒介，3 个法术槽，自带两个一星法术（星辉之矢 + 星界之帷），
拿在手上时 **+35% 星辉法术强度**（乘算）。

**铁魔法怎么认定「这物品能施法」**（反编译 api jar 确认）：

1. 物品要实现 `ISpellbook` —— 它是**空接口**，没有任何方法，纯粹是身份标记
2. 物品上要挂 `ISpellContainer`（法术槽数据）

第二个条件交给 `IPresetSpellContainer.initializeSpellContainer(ItemStack)` 回调，铁魔法在物品生成时调用它。
所以法杖类只要实现这两个接口 + 在回调里建容器即可，**不用去碰 UI、施法逻辑、Curios 集成** —— 那些都在铁魔法那边。

```java
ISpellContainer container = ISpellContainer.create(3, true, true); // 槽位数, 必须装备, 开轮盘
container.addSpell(ModSpells.STARLIGHT_BOLT.get(), 1, true, stack);
ISpellContainer.set(stack, container);
```

物品模型走 `item/handheld`（斜握），贴图在 `textures/item/starlight_staff.png`（16×16，脚本生成）。

## 法术一览（v0.3）

| 法术 | 稀有度 | 吟唱 | 作用 | 法力 |
|---|---|---|---|---|
| 星辉之矢 `starlight_bolt` | COMMON | LONG 16t | 射线贯穿，命中贴地开法阵 | 20 + 5/L |
| 星界之帷 `astral_veil` | UNCOMMON | INSTANT | 抗性 + 吸收，脚下起法阵 | 30 + 8/L |
| 星辉新星 `starlight_nova` | RARE | INSTANT | 周身三环爆发 + 击退 | 40 + 10/L |
| 星轨跃迁 `starblink` | UNCOMMON | INSTANT | 视线内瞬移，两端留残影 | 25 + 6/L |
| 星陨 `comet_strike` | EPIC | LONG 30t | 48 格内落点打击 + 冲击环 | 60 + 15/L |

五个法术凑成一套完整手感：**单体输出 / 自保 / 清场 / 位移 / 远程爆发**。

## 渲染层（v0.2 新增）

法术的视觉效果分三层，每一层都是独立可换的：

| 层 | 实现 | 文件 |
|---|---|---|
| 粒子 | 自定义 `SimpleParticleType` + 客户端 `TextureSheetParticle` | `registry/ModParticles.java`、`client/particle/StarlightParticle.java` |
| 地面法阵 | 自定义实体 + 自定义渲染器（贴地四边形，自发光、随时间旋转展开） | `entity/StarlightCircleEntity.java`、`client/render/StarlightCircleRenderer.java` |
| 注册 | 渲染器 / 粒子工厂的客户端注册 | `client/ClientSetup.java` |

**为什么法阵不用粒子**：粒子永远正对摄像机、还会自转，做不了贴地的图案。必须用实体 + 渲染器，
让四边形绕 X 轴 -90° 躺平，才能铺在地面上。

素材：

- `assets/starlight_arcana/textures/particle/starlight.png` — 16×16 亮火花
- `assets/starlight_arcana/textures/particle/stardust.png` — 16×16 暗星尘
- `assets/starlight_arcana/textures/entity/starlight_circle.png` — 512×512 地面法阵
- `assets/starlight_arcana/particles/*.json` — 粒子贴图声明

重新生成素材：

```bash
python tools/make_render_assets.py
```

法阵图来自 `magic-vfx/out/spell_circle.png`（那套 2048 渲染的直接复用），改那边的配色会自动反映到这里。

## 环境（已装好）

工程旁边有个 `.tools/` 目录，里面是**已经装好并验证过**的工具链，不污染系统环境变量：

| 目录 | 内容 |
|---|---|
| `.tools/jdk-17.0.21.1+2` | Microsoft OpenJDK **17.0.21.1**（`java -version` 已验证） |
| `.tools/gradle-8.5` | Gradle **8.5**（`gradle --version` / `gradle help` 已验证） |
| `.tools/gradle-home` | 依赖缓存（约 980 MB 全在 `.tools` 里） |

一键脚本：

```powershell
.\build.ps1            # 编译出 jar
.\build.ps1 runClient  # 启动游戏测试
```

脚本自己设 `JAVA_HOME` / `GRADLE_USER_HOME`，不用改系统变量。

> **已知问题**：在这台机器上跑 `gradle build` 会在 ForgeGradle 的工程配置阶段卡死（CPU 归零、无网络连接、没有子进程）。
> 纯 Gradle 任务（`gradle help`）5 秒就成功，说明 JDK 和 Gradle 本身没问题，卡的是 Forge 插件。
> 换一台机器或换 IntelliJ IDEA 导入，通常不会复现。

前置：**JDK 17**（不是 21）、Gradle 8.5+，以及能访问 `maven.minecraftforge.net`、`libraries.minecraft.net`、`code.redspace.io` 的网络。

```bash
# 在能联网的环境里
./gradlew build          # 没有 wrapper 就先 `gradle wrapper --gradle-version 8.5`
./gradlew runClient      # 会带上 ISS 3.16.4 + irons_lib 2.4.0 一起启动
```

IntelliJ IDEA 直接 `File > Open` 选这个目录，用 Gradle 导入即可，不需要 wrapper。

`runClient` 里验证顺序建议：

1. 日志里有 `[Starlight Arcana] loaded`，没有 `RegistryObject not present` 的崩溃 → 注册全过。
2. 创造模式给一本法术书，把 `星辉之矢` 刻进去 —— 说明法术注册和学派绑定通了。
3. 施法后看有没有光束粒子、怪掉血 → `onCast` 被执行。
4. 打开法术选择轮盘，看图标是不是正常显示 → 图标路径对不对。

## 三个最容易踩的坑

1. **别用 JDK 21 跑 Gradle。** Forge 1.20.1 的 ForgeGradle 在 21 上会出 mixin 相关的类版本错误，必须是 17。
2. **`getDefaultConfig()` 里 `build()` 会抛异常。** `setMinRarity`、`setSchoolResource`、`setMaxLevel` 少一个就在类加载时炸。
3. **学派属性必须挂到实体上。** 少了 `EntityAttributeModificationEvent` 那一步，`getAttributeValue()` 会直接抛 `IllegalArgumentException`，而且报错点看起来很莫名。

## 下一步能加什么

- **自定义粒子**：现在用的是 `END_ROD` / `ELECTRIC_SPARK` 两个原版粒子。要做 `magic-vfx/out/` 里那种星辉拖尾，需要注册 `SimpleParticleType` + 写 `ParticleProvider`，那是客户端代码，我可以接着写。
- **自定义伤害类型**：加 `data/starlight_arcana/damage_type/starlight_magic.json`，把 `ModSchools` 里的 `DamageTypes.MAGIC` 换成它，星辉抗性才真正参与减伤。
- **法术书/法杖**：给学派配一把专属法杖，需要 `ExtendedSwordItem` 或自定义 `ISpellbook` 实现。
- **掉落与合成**：`needsLearning()`、`allowLooting()`、`canBeCraftedBy()` 都在 `AbstractSpell` 里可覆盖。

## 素材重出

```bash
python tools/make_icons.py     # 重新生成两张法术图标 + 预览图
```

改 `CORE` / `RIM` 两个颜色就能整体换色；改 `icon_bolt()` / `icon_veil()` 里的几何就能换形状。
