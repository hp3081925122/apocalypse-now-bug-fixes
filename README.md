# Apocalypse Now Bug Fixes

Non-invasive bug-fix, dedicated server crash repair, anti-dupe, and performance addon for **Apocalypse Now** (`apocalypsenow` `3.0.5`, Minecraft 1.20.1 Forge).

## Highlights
- **Crashes & Anti-Dupe**: Isolates `ApocalypsenowModCuriosRenderers` on physical dedicated servers (`MCR-03`), fixes `Pan` / `Brokenleg` null-sound crashes, TitleScreen keybind NPE, `FurnitureWrench` metal-shelf container duplication, and `Climbingropewithhook` infinite rope dupe & Bedrock destruction.
- **Medical, Potions & Combat**: Eliminates `MCR-55` `ConcurrentModificationException` crashes during `applyEffectTick` and `removeAllEffects()` (milk / `/effect clear`), migrates all 9 potion expiry hooks to `MobEffectEvent.Expired` (`MCR-25`), removes `Zombification`'s 24,000-tick queue flood, fixes `PainKillers`, `Stringandneedle`, `Morphine`, `Cleanrags`, `Saline`, `Falldamage`, `Infectionaply`, and `CookednoodlesItem`.
- **Spawning, AI & Projectiles**: Fixes 60 zombie light checks (`getLightEmission == 0`), restricts spawning to Overworld excluding safe biomes, clamps all 111 tracking ranges (`MCR-14`), fixes persistent NPCs locking the animal cap, caps Horde / `PopulationDensity` bursts with anti-recursion tags, restores friendly Military combat AI + Iron Golem truce + Military Medic healing, and fixes all 18 projectiles (`MCR-18`/`MCR-19`/`MCR-33`, including `Coktelmolotov` `x * 3.0 -> x + 3.0`, `Pepperspray` `setOwner`, and `Improvisedgrenade` self-damage).
- **Containers, Blocks & Client Rendering**: Unpacks structure container `LootTable`s with `ServerPlayer` context across all 27 menus (`MCR-63`), fixes `stillValid` (`MCR-13`) & `moveItemStackTo` (`MCR-61`), fixes 68 `BlockEntity` cap leaks & 18 pseudo-container hopper voids (`MCR-11`), restores 197 `MapColor`s (`MCR-07`), 60 lighting/occlusion defects (`MCR-09`), and 31 self-ticking block storms (`MCR-10`); caches all 87 3D armors (`MCR-37`, auto-yielding to `Apocalypse Patches`) and 93 `MobRenderer` textures (`MCR-39`).
- **Datapacks & Built-in TOP Resource Pack**: Fixes all 261 broken custom models (`MCR-42`, `DeceasedCraft_OpenBeta#2`), `comically_large_spoon` texture, 22 recipes (10 legacy `smithing`, 10 `smithing_transform`, `rockeyhelmetrecipe`, `cookedbeenscamp`), 16 tags, 5 advancements, 17 loot tables, 6 Better Combat weapon attributes, and ships 1,501 symmetric `en_us` / `zh_cn` localization keys.

See [扫描与修复记录.md](扫描与修复记录.md) for the full 63-item MCreator audit log and dual-side verification report.

## Build
```bash
cd 1201-forge-apocalypsenowbugfix
./gradlew clean build
```
