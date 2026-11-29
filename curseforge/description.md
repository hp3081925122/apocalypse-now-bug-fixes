**Apocalypse Now Bug Fixes** is a non-invasive bug-fix, stability, and performance addon for **Apocalypse Now**, fixing crashes, dupes, broken spawns, medical bugs, missing models, and armor FPS lag while preserving the original experience.

## What It Fixes
- **Crashes & Anti-Dupe**: Fixes dedicated server Curios startup crashes, Pan hit null-sound crashes, title-screen keybind NPE, Furniture Wrench shelf duplication, and Climbing Rope dupe & Bedrock breaking.
- **Medical & Potions**: Stops `/effect clear`, milk, and NVG/Walking ticks from causing CME crashes; fixes Zombification queue floods and cure-kills, Painkillers full-heal, bandages causing infection, stitching causing bleeding, and unedible Cooked Instant Noodles.
- **Spawning, AI & Projectiles**: Fixes zombies ignoring torch light/daytime and spawning across dimensions, clamps 111 tracking ranges, stops persistent NPCs locking the animal cap, caps Horde spikes, adds friendly Soldier combat AI & Medic healing, and fixes all 18 projectiles.
- **Rendering, Blocks & Containers**: Caches 87 3D armors (auto-yields to *Apocalypse Patches*) and 93 mob textures, fixes HUD overlays & invisible Curios, unpacks structure container loot with player/luck, stops barrel hopper-voiding, restores 197 map colors, lighting, and 31 self-ticking blocks.
- **Models, Recipes & Translations**: Fixes 261 broken custom models causing `FileNotFoundException` spam, smithing/flame/campfire Beans recipes, Curios tags, 82 zero-mining-speed items, and ships full `en_us` / `zh_cn` localization.

Configurable in `apocalypsenowbugfix-common.toml` and `apocalypsenowbugfix-client.toml`.  
Source Code: https://github.com/hp3081925122/apocalypse-now-bug-fixes

---

**Apocalypse Now Bug Fixes（末日降临漏洞修复）** 是面向 **末日降临（Apocalypse Now）** 的非侵入式漏洞修复与性能优化补丁，在保留原版体验的前提下根治高危崩服、刷物、卡顿与兼容缺陷。

## 修复内容
- **崩服与防刷物**：修复专服 Curios 启动崩服、平底锅空音效崩服、标题界面按键 NPE、家具扳手货架刷物及攀岩绳刷绳与破坏基岩。
- **医疗与药水**：根治 `/effect clear`、喝牛奶及夜视/行走引发的 CME 崩服，消除尸变队列雪崩与净化秒杀，修复止痛药回满血、绷带致感染、缝合致流血与熟泡面无法食用。
- **刷怪、AI 与投射物**：修复僵尸无视火把/白天及跨维暴刷，收敛 111 个实体追踪半径，修复持久化锁死动物池与尸潮卡服，补齐友军军人 AI 与军医回血，修复全 18 种投射物。
- **渲染、方块与容器**：缓存 87 套 3D 盔甲（自动避让 *Apocalypse Patches*）与 93 个生物纹理，修复 HUD 与 Curios 隐身，为结构容器按玩家幸运解包战利品，封禁油桶漏斗吞物，补齐 197 个地图色与光照并治理 31 个空转方块。
- **模型、配方与汉化**：修复 261 个模型报错刷屏、锻造/火焰/烤豆配方、Curios 标签、82 件 0 挖速物品，内置完整中英文（`en_us` / `zh_cn`）本地化。

可在 `apocalypsenowbugfix-common.toml` 与 `apocalypsenowbugfix-client.toml` 中独立开关。  
源码仓库：https://github.com/hp3081925122/apocalypse-now-bug-fixes
