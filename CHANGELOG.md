# Changelog

All notable changes to Starlight Arcana.

## [0.4.0] — 星辉法杖

### Added
- **星辉法杖** (`starlight_staff`)：3 个法术槽，自带星辉之矢与星界之帷各一星，
  手持时 +35% 星辉法术强度（乘算）。
- 法杖合成配方：紫水晶碎片 ×2 + 木棍 ×2，斜向排布。
- 配方解锁：第一次捡到紫水晶碎片时自动加入配方书。

### Notes
- 法杖通过 `ISpellbook`（空标记接口）+ `IPresetSpellContainer` 接入铁魔法的施法体系，
  没有自己实现施法逻辑。

## [0.3.0] — 三个新法术

### Added
- **星辉新星** (`starlight_nova`)：RARE，以自身为圆心三环爆发，附带击退。
- **星轨跃迁** (`starblink`)：UNCOMMON，视线内瞬移，起终点各留一枚法阵残影。
- **星陨** (`comet_strike`)：EPIC，48 格内落点打击，24 格高空落下 + 地面冲击环。
- 每个法术的独立图标（程序生成，见 `tools/make_icons.py`）。

## [0.2.0] — 渲染层

### Added
- 自定义粒子 `starlight`（亮火花）与 `stardust`（星尘），带淡出、收缩、自旋。
- **地面法阵**：自定义实体 `StarlightCircleEntity` + 渲染器，
  绕 X 轴躺平、随时间旋转、从 45% 展开到 3 格、淡入淡出。
- 法术的视觉效果改为三层：弹道粒子 / 命中爆散 / 地面法阵。

### Changed
- 星辉之矢与星界之帷不再使用原版 `END_ROD`，改用本模组粒子。

## [0.1.0] — 首个版本

### Added
- 新学派 **星辉 (Starlight)**：法术强度与法术抗性两条属性，聚焦物标签 `starlight_focus`。
- **星辉之矢** (`starlight_bolt`)：COMMON，16 刻吟唱，沿视线贯穿。
- **星界之帷** (`astral_veil`)：UNCOMMON，瞬发，抗性 + 吸收。
- 中英文语言文件、法术图标、学派图鉴文本。
