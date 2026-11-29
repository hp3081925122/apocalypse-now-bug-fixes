package com.hp.apocalypsenowbugfix.helper;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.mixin.entity.EntityTypeBuilderAccessor;
import net.mcreator.apocalypsenow.ApocalypsenowMod;
import net.mcreator.apocalypsenow.configuration.ApocalypsenowconfigurationConfiguration;
import net.mcreator.apocalypsenow.entity.DropboxEntity;
import net.mcreator.apocalypsenow.entity.MedicaldropboxEntity;
import net.mcreator.apocalypsenow.entity.Military01Entity;
import net.mcreator.apocalypsenow.entity.Military02Entity;
import net.mcreator.apocalypsenow.entity.MilitaryMedicEntity;
import net.mcreator.apocalypsenow.entity.MilitarydropEntity;
import net.mcreator.apocalypsenow.entity.SpraypeppergasEntity;
import net.mcreator.apocalypsenow.entity.Survivor10Entity;
import net.mcreator.apocalypsenow.entity.Survivor1Entity;
import net.mcreator.apocalypsenow.entity.Survivor2Entity;
import net.mcreator.apocalypsenow.entity.Survivor3Entity;
import net.mcreator.apocalypsenow.entity.Survivor4Entity;
import net.mcreator.apocalypsenow.entity.Survivor5Entity;
import net.mcreator.apocalypsenow.entity.Survivor6Entity;
import net.mcreator.apocalypsenow.entity.Survivor7Entity;
import net.mcreator.apocalypsenow.entity.Survivor8Entity;
import net.mcreator.apocalypsenow.entity.Survivor9Entity;
import net.mcreator.apocalypsenow.entity.Walker16Entity;
import net.mcreator.apocalypsenow.init.ApocalypsenowModBlocks;
import net.mcreator.apocalypsenow.init.ApocalypsenowModEntities;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.procedures.ClimbingropewithhookProjectileHitsLivingEntityProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 末日降临实体、刷怪、AI、投射物与空投箱修复辅助类。
 * 遵循 MCR-44 规范，将所有静态常量与公共逻辑统一集中于本类，禁止在 mixin 包中放置静态字段或工具逻辑。
 */
public final class ApocEntityHelper {
    // 玩家交互持久化标记键（右键设守卫后保持不消失）
    public static final String TAG_PLAYER_INTERACTED = "apocbugfix_player_interacted";
    // 人口密度或尸潮派生实体标记键（防止 PopulationDensity 自我递归爆炸）
    public static final String TAG_POPULATION_DERIVED = "apocbugfix_population_derived";

    // 收敛后的合理追踪半径（单位：区块）
    private static final int TRACKING_RANGE_MOB = 8;
    private static final int TRACKING_RANGE_DROPBOX = 10;
    private static final int TRACKING_RANGE_PROJECTILE = 4;

    // 投射物最大存活时间上限（60 秒 = 1200 tick）
    public static final int MAX_PROJECTILE_LIFE_TICKS = 1200;

    // 55 种僵尸地牢刷怪笼收敛后的单项权重（55 * 5 = 275，不再把原版 400 权重稀释至 3.88%）
    private static final int REDUCED_DUNGEON_MOB_WEIGHT = 5;

    // 幸存者交互提示可翻译键
    public static final String LANG_KEY_SURVIVOR_WALKING = "message.apocalypsenowbugfix.survivor.walking";
    public static final String LANG_KEY_SURVIVOR_ON_GUARD = "message.apocalypsenowbugfix.survivor.on_guard";

    // 3 个空投箱注册名集合
    private static final Set<String> DROPBOX_REGISTRY_NAMES = Set.of(
            "dropbox",
            "medicaldropbox",
            "militarydrop"
    );

    // 全部 18 个投射物注册名集合
    private static final Set<String> PROJECTILE_REGISTRY_NAMES = Set.of(
            "baseballball_projectile",
            "climbingropewithhook_projectile",
            "cocktelmolotov_3_projectile",
            "coktelmolotov_2_projectile",
            "coktelmolotovv_projectile",
            "dynamite_projectile",
            "dynamite_roll_projectile",
            "easteregg_projectile",
            "improvisedbomb_projectile",
            "improviseddynamiteroll_projectile",
            "improvisedgrenade_projectile",
            "nailprojectile",
            "pipebomb_projectile",
            "shuriken_projectile",
            "spraypeppergas",
            "tenisball_projectile",
            "throwableknife_projectile",
            "throwingaxe_projectile"
    );

    // 10 个幸存者注册名集合
    private static final Set<String> SURVIVOR_REGISTRY_NAMES = Set.of(
            "survivor_1", "survivor_2", "survivor_3", "survivor_4", "survivor_5",
            "survivor_6", "survivor_7", "survivor_8", "survivor_9", "survivor_10"
    );

    // 3 个友军军人注册名集合
    private static final Set<String> FRIENDLY_MILITARY_REGISTRY_NAMES = Set.of(
            "military_01", "military_02", "military_medic"
    );

    // 燃烧瓶合法相对水平偏移表（已将致命的 x * 3.0 修正为 x + 3.0 并去重）
    private static final int[][] MOLOTOV_FIRE_OFFSETS = new int[][]{
            {0, 0}, {1, 0}, {-1, 0}, {2, 0}, {-2, 0}, {-3, 0}, {3, 0},
            {4, 5}, {0, 1}, {0, 2}, {0, 3}, {0, 4}, {0, 5},
            {2, 1}, {1, 1}, {-1, 1}, {-2, -2}, {-1, -1}, {-1, -2}, {0, -1}
    };

    // 人口密度派生时的线程内防重入锁（与 NBT 标记构成双保险）
    private static final ThreadLocal<Boolean> POPULATION_SPAWNING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    // 攀岩绳命中方块时用于抑制创造模式重复掉落的线程上下文
    private static final ThreadLocal<Boolean> ROPE_CREATIVE_SHOT = ThreadLocal.withInitial(() -> Boolean.FALSE);

    // 季节刷怪日期缓存，避免刷怪热路径每帧构造 Calendar 实例（每 60 秒刷新一次）
    private static volatile long cachedDateEpochMillis = 0L;
    private static volatile LocalDate cachedLocalDate = LocalDate.now();

    private ApocEntityHelper() {
    }

    // ==================== 1. 实体注册、分类、尺寸、追踪半径与地牢权重 ====================

    /**
     * 在 ApocalypsenowModEntities#register 阶段统一修正追踪半径、分类与碰撞箱尺寸。
     * 同时覆盖原版 clientTrackingRange 与 Forge 1.20.1 trackingRangeSupplier，确保双路径生效。
     */
    public static void configureEntityBuilder(String registryName, EntityType.Builder<?> builder) {
        if (registryName == null || builder == null || !ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            return;
        }
        int trackingRange;
        if (DROPBOX_REGISTRY_NAMES.contains(registryName)) {
            trackingRange = TRACKING_RANGE_DROPBOX;
        } else if (PROJECTILE_REGISTRY_NAMES.contains(registryName)) {
            trackingRange = TRACKING_RANGE_PROJECTILE;
        } else {
            trackingRange = TRACKING_RANGE_MOB;
        }
        builder.clientTrackingRange(trackingRange).setTrackingRange(trackingRange);

        // 修复 Looter1 错设 MobCategory.AMBIENT 导致的半空刷新及和平模式刷删死循环
        if ("looter_1".equals(registryName)) {
            ((EntityTypeBuilderAccessor) builder).apocbugfix$setCategory(MobCategory.MONSTER);
        }

        // 修复 MilitarydropEntity 尺寸错配（0.6x1.8 对齐为与其他两个空投箱一致的 1.0x1.0）
        if ("militarydrop".equals(registryName)) {
            builder.sized(1.0F, 1.0F);
        }
    }

    /**
     * 收敛 55 种僵尸注入原版地牢刷怪笼的过高权重。
     */
    public static int adjustDungeonMobWeight(int originalWeight) {
        if (!ApocalypseNowBugFixConfig.isFixDungeonSpawnerDilutionEnabled()) {
            return originalWeight;
        }
        return Math.min(originalWeight, REDUCED_DUNGEON_MOB_WEIGHT);
    }

    /**
     * 判断继承 Monster 的模组实体是否应在和平模式下保留（3 个空投箱与 10 个幸存者）。
     */
    public static boolean shouldKeepInPeaceful(Monster monster) {
        return monster instanceof DropboxEntity
                || monster instanceof MedicaldropboxEntity
                || monster instanceof MilitarydropEntity
                || isSurvivorEntity(monster);
    }

    /**
     * 判断实体是否为 10 种幸存者之一。
     */
    public static boolean isSurvivorEntity(@Nullable Entity entity) {
        return entity instanceof Survivor1Entity
                || entity instanceof Survivor2Entity
                || entity instanceof Survivor3Entity
                || entity instanceof Survivor4Entity
                || entity instanceof Survivor5Entity
                || entity instanceof Survivor6Entity
                || entity instanceof Survivor7Entity
                || entity instanceof Survivor8Entity
                || entity instanceof Survivor9Entity
                || entity instanceof Survivor10Entity;
    }

    /**
     * 判断实体是否为 3 种友军军人之一。
     */
    public static boolean isFriendlyMilitaryEntity(@Nullable Entity entity) {
        return entity instanceof Military01Entity
                || entity instanceof Military02Entity
                || entity instanceof MilitaryMedicEntity;
    }

    /**
     * 判断实体是否为友军 NPC（友军军人或幸存者）。
     */
    public static boolean isFriendlyNpc(@Nullable Entity entity) {
        return isFriendlyMilitaryEntity(entity) || isSurvivorEntity(entity);
    }

    /**
     * 按实体类型判断是否为友军 NPC（供铁傀儡 canAttackType 过滤）。
     */
    public static boolean isFriendlyNpcType(@Nullable EntityType<?> type) {
        if (type == null) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (key == null || !"apocalypsenow".equals(key.getNamespace())) {
            return false;
        }
        String path = key.getPath();
        return FRIENDLY_MILITARY_REGISTRY_NAMES.contains(path) || SURVIVOR_REGISTRY_NAMES.contains(path);
    }

    /**
     * 决定 13 个自然刷新人类 NPC 是否允许在远离玩家时正常退场。
     * 若玩家已对其命名、设为守卫交互过或显式标记持久化，则保持持久不消失。
     */
    public static boolean shouldNaturalHumanDespawn(Mob mob) {
        if (mob == null) {
            return true;
        }
        if (mob.isPersistenceRequired() || mob.hasCustomName()) {
            return false;
        }
        return !mob.getPersistentData().getBoolean(TAG_PLAYER_INTERACTED);
    }

    // ==================== 2. 刷怪条件、光照、维度与季节缓存 ====================

    private static boolean getModConfigBool(ForgeConfigSpec.ConfigValue<Boolean> value, boolean fallback) {
        return ApocalypsenowconfigurationConfiguration.SPEC.isLoaded() ? Boolean.TRUE.equals(value.get()) : fallback;
    }

    private static double getModConfigDouble(ForgeConfigSpec.ConfigValue<Double> value, double fallback) {
        if (!ApocalypsenowconfigurationConfiguration.SPEC.isLoaded()) {
            return fallback;
        }
        Double raw = value.get();
        return raw != null ? raw : fallback;
    }

    /**
     * 获取当前缓存的本地日期（每 60 秒刷新一次，避免刷怪热路径反复分配 Calendar）。
     */
    private static LocalDate getCachedDate() {
        long now = System.currentTimeMillis();
        if (now - cachedDateEpochMillis > 60_000L) {
            cachedLocalDate = LocalDate.now();
            cachedDateEpochMillis = now;
        }
        return cachedLocalDate;
    }

    /**
     * 判断世界是否为主世界（兼容 Level 与 WorldGenLevel / WorldGenRegion）。
     */
    public static boolean isOverworld(@Nullable LevelAccessor world) {
        if (world == null) {
            return false;
        }
        ResourceKey<Level> dimension = null;
        if (world instanceof Level level) {
            dimension = level.dimension();
        } else if (world instanceof WorldGenLevel worldGenLevel) {
            dimension = worldGenLevel.getLevel().dimension();
        }
        return dimension == Level.OVERWORLD;
    }

    /**
     * 校验主世界且排除蘑菇岛与深暗之域等安全群系。
     */
    public static boolean isOverworldAndSafeBiome(@Nullable LevelAccessor world, BlockPos pos) {
        if (world == null || pos == null || !isOverworld(world)) {
            return false;
        }
        Holder<Biome> biome = world.getBiome(pos);
        return !biome.is(Biomes.MUSHROOM_FIELDS) && !biome.is(Biomes.DEEP_DARK);
    }

    /**
     * 原版标准怪物暗度与非和平难度检查，彻底替代错误的方块自发光度判定。
     */
    public static boolean isDarkEnoughForMonster(@Nullable LevelAccessor world, BlockPos pos) {
        if (world == null || pos == null) {
            return false;
        }
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (world instanceof ServerLevelAccessor serverLevelAccessor) {
            return Monster.isDarkEnoughToSpawn(serverLevelAccessor, pos, serverLevelAccessor.getRandom());
        }
        return world.getBrightness(LightLayer.BLOCK, pos) == 0 && world.getMaxLocalRawBrightness(pos) <= 0;
    }

    /**
     * 修复后的行尸/爬行者刷怪条件（37 个实体）。
     */
    public static boolean canSpawnWalkers(LevelAccessor world, double x, double y, double z) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_SPAWN, true)
                || !getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_RUNNERS_SPAWN, true)) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        return isOverworldAndSafeBiome(world, pos) && isDarkEnoughForMonster(world, pos);
    }

    /**
     * 修复后的奔跑者刷怪条件（22 个实体）。
     */
    public static boolean canSpawnRunners(LevelAccessor world, double x, double y, double z) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_RUNNERS_SPAWN, true)
                || !getModConfigBool(ApocalypsenowconfigurationConfiguration.RUNNERS_SPAWN, true)) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        return isOverworldAndSafeBiome(world, pos) && isDarkEnoughForMonster(world, pos);
    }

    /**
     * 修复后的圣诞老人行尸刷怪条件（修复 12 月索引错写为 12 导致的永久绝版，并修复光照与维度）。
     */
    public static boolean canSpawnSantaWalker(LevelAccessor world, double x, double y, double z) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_RUNNERS_SPAWN, true)) {
            return false;
        }
        LocalDate date = getCachedDate();
        if (date.getMonth() != Month.DECEMBER || date.getDayOfMonth() < 25) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        return isOverworldAndSafeBiome(world, pos) && isDarkEnoughForMonster(world, pos);
    }

    /**
     * 修复后的复活节兔行尸刷怪条件（使用缓存日期，补主世界、安全群系与非和平暗度检查）。
     */
    public static boolean canSpawnEasterWalker(LevelAccessor world, double x, double y, double z) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_RUNNERS_SPAWN, true)) {
            return false;
        }
        if (getCachedDate().getMonth() != Month.APRIL) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        return isOverworldAndSafeBiome(world, pos) && isDarkEnoughForMonster(world, pos);
    }

    /**
     * 修复后的尸潮刷怪条件（补主世界、安全群系与原版暗度检查，保留困难模式限制）。
     */
    public static boolean canSpawnHorde(LevelAccessor world, double x, double y, double z) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.HORDES_SPAWN, true)
                || !getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_RUNNERS_SPAWN, true)) {
            return false;
        }
        if (world == null || world.getDifficulty() != Difficulty.HARD) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        return isOverworldAndSafeBiome(world, pos) && isDarkEnoughForMonster(world, pos);
    }

    /**
     * 修复后的掠夺者刷怪条件（补安全群系与原版非和平暗度检查）。
     */
    public static boolean canSpawnLooter(LevelAccessor world, double x, double y, double z) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.LOOTERS_SPAWN, true)) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        return isOverworldAndSafeBiome(world, pos) && isDarkEnoughForMonster(world, pos);
    }

    /**
     * 修复后的人类通用世界级刷怪条件（主世界且白天且配置开启）。
     */
    public static boolean canSpawnHumansInWorld(@Nullable LevelAccessor world) {
        if (world == null || !getModConfigBool(ApocalypsenowconfigurationConfiguration.HUMANS_SPAWN, true)) {
            return false;
        }
        if (!isOverworld(world)) {
            return false;
        }
        Level level = null;
        if (world instanceof Level directLevel) {
            level = directLevel;
        } else if (world instanceof WorldGenLevel worldGenLevel) {
            level = worldGenLevel.getLevel();
        }
        return level != null && level.isDay();
    }

    /**
     * 结合坐标的人类刷怪校验（用于 17 个人类实体的 SpawnPlacements 谓词）：
     * 限制主世界、排除蘑菇岛/深暗之域、必须地表可见天空，非幸存者类需非和平难度。
     */
    public static boolean canSpawnHumanAt(EntityType<?> entityType, ServerLevelAccessor world, BlockPos pos) {
        if (!canSpawnHumansInWorld(world)) {
            return false;
        }
        if (!isOverworldAndSafeBiome(world, pos)) {
            return false;
        }
        // 禁止在地下深洞刷出地表人类
        if (!world.canSeeSky(pos)) {
            return false;
        }
        // 非幸存者人类在和平模式下不刷新
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        boolean isSurvivor = key != null && "apocalypsenow".equals(key.getNamespace())
                && SURVIVOR_REGISTRY_NAMES.contains(key.getPath());
        if (!isSurvivor && world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        return true;
    }

    /**
     * 结合坐标的环境生物（老鼠/蟑螂）刷怪校验：
     * 限制主世界、排除蘑菇岛/深暗之域、禁止在水中或海底刷新。
     */
    public static boolean canSpawnAmbientAt(ServerLevelAccessor world, BlockPos pos) {
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.AMBIENT_SPAWN, true)) {
            return false;
        }
        if (!isOverworldAndSafeBiome(world, pos)) {
            return false;
        }
        if (!world.getFluidState(pos).isEmpty()) {
            return false;
        }
        BlockPos below = pos.below();
        return !world.getBlockState(below).isAir() && world.getFluidState(below).isEmpty();
    }

    // ==================== 3. 尸潮上限保护与 PopulationDensity 防核爆 ====================

    /**
     * 按配置上限分波安全刷出尸潮（覆盖 Horde1~5），防止单次硬刷 168 只卡服或往未加载区块/墙内硬塞实体。
     */
    public static void spawnCappedHorde(LevelAccessor world, double x, double y, double z, int tier) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        if (random.nextDouble() >= 0.2D) {
            return;
        }
        int originalCount = switch (tier) {
            case 1 -> 12;
            case 2 -> 24;
            case 3 -> 48;
            case 4 -> 84;
            default -> 168;
        };
        int maxBurst = Math.max(1, ApocalypseNowBugFixConfig.getMaxHordeBurstSpawns());
        int totalToSpawn = Math.min(originalCount, maxBurst);

        BlockPos center = BlockPos.containing(x, y, z);
        if (!serverLevel.hasChunkAt(center)) {
            return;
        }

        // 检查周围 32 格内现有亡灵密度，避免重叠触发尸潮堆爆服务器
        int nearbyUndead = countNearbyUndead(serverLevel, center, 32.0D);
        int localBudget = Math.max(0, Math.max(maxBurst * 2, 32) - nearbyUndead);
        totalToSpawn = Math.min(totalToSpawn, localBudget);
        if (totalToSpawn <= 0) {
            return;
        }

        List<RegistryObject<? extends EntityType<? extends Entity>>> pool = getHordeEntityPool(tier);
        int waveSize = 6;
        int waveCount = (totalToSpawn + waveSize - 1) / waveSize;
        int remaining = totalToSpawn;

        for (int wave = 0; wave < waveCount; wave++) {
            int countInWave = Math.min(waveSize, remaining);
            remaining -= countInWave;
            int delayTicks = 20 + wave * 20;
            ApocalypsenowMod.queueServerWork(delayTicks, () -> {
                if (serverLevel.getServer().isStopped() || !serverLevel.hasChunkAt(center)) {
                    return;
                }
                if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
                    return;
                }
                int currentNearby = countNearbyUndead(serverLevel, center, 32.0D);
                int hardLimit = Math.max(maxBurst * 2, 32);
                if (currentNearby >= hardLimit) {
                    return;
                }
                int allowed = Math.min(countInWave, hardLimit - currentNearby);
                RandomSource waveRandom = serverLevel.getRandom();
                for (int i = 0; i < allowed; i++) {
                    RegistryObject<? extends EntityType<? extends Entity>> entry = pool.get(waveRandom.nextInt(pool.size()));
                    BlockPos safePos = findSafeSpawnPos(serverLevel, center, 4);
                    if (safePos != null) {
                        spawnDerivedZombie(serverLevel, entry.get(), safePos);
                    }
                }
            });
        }
    }

    /**
     * 获取不同等级尸潮对应的原版僵尸类型池。
     */
    private static List<RegistryObject<? extends EntityType<? extends Entity>>> getHordeEntityPool(int tier) {
        List<RegistryObject<? extends EntityType<? extends Entity>>> pool = new ArrayList<>();
        pool.add(ApocalypsenowModEntities.RUNNER_34);
        pool.add(ApocalypsenowModEntities.RUNNER_35);
        pool.add(ApocalypsenowModEntities.RUNNER_45);
        pool.add(ApocalypsenowModEntities.RUNNER_50);
        if (tier >= 2) {
            pool.add(ApocalypsenowModEntities.WALKER_12);
            pool.add(ApocalypsenowModEntities.WALKER_13);
            pool.add(ApocalypsenowModEntities.WALKER_15);
            pool.add(ApocalypsenowModEntities.WALKER_17);
            pool.add(ApocalypsenowModEntities.WALKER_18);
            pool.add(ApocalypsenowModEntities.WALKER_19);
            pool.add(ApocalypsenowModEntities.WALKER_20);
            pool.add(ApocalypsenowModEntities.WALKER_26);
            pool.add(ApocalypsenowModEntities.WALKER_27);
        }
        if (tier >= 3) {
            pool.add(ApocalypsenowModEntities.RUNNER_36);
            pool.add(ApocalypsenowModEntities.RUNNER_37);
            pool.add(ApocalypsenowModEntities.RUNNER_40);
            pool.add(ApocalypsenowModEntities.RUNNER_42);
            pool.add(ApocalypsenowModEntities.RUNNER_43);
            pool.add(ApocalypsenowModEntities.RUNNER_54);
            pool.add(ApocalypsenowModEntities.WALKER_16);
        }
        if (tier >= 4) {
            pool.add(ApocalypsenowModEntities.WALKER_3);
            pool.add(ApocalypsenowModEntities.WALKER_30);
        }
        if (tier >= 5) {
            pool.add(ApocalypsenowModEntities.RUNNER_46);
            pool.add(ApocalypsenowModEntities.RUNNER_52);
        }
        return pool;
    }

    /**
     * 安全处理 PopulationDensityProcedure：
     * 1. 仅服务端主世界执行，跳过磁盘加载与派生标记实体；
     * 2. 修复精确浮点相等判断，支持 0.1~0.5 区间值；
     * 3. 限制周围 32 格内亡灵总数不超过配置上限，并在生成前打上派生 NBT 标记彻底杜绝链式指数繁殖。
     */
    public static void handlePopulationDensity(@Nullable LevelAccessor world, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || serverLevel.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (Boolean.TRUE.equals(POPULATION_SPAWNING.get())) {
            return;
        }
        if (serverLevel.dimension() != Level.OVERWORLD || serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (living.getMobType() != MobType.UNDEAD) {
            return;
        }
        if (living.getPersistentData().getBoolean(TAG_POPULATION_DERIVED)) {
            return;
        }
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.WALKERS_RUNNERS_SPAWN, true)) {
            return;
        }
        double density = getModConfigDouble(ApocalypsenowconfigurationConfiguration.POPULATION_DENSITY, 0.0D);
        if (density <= 0.0D) {
            return;
        }

        double chance;
        int extraCount;
        if (density < 0.15D) {
            chance = 0.05D;
            extraCount = 1;
        } else if (density < 0.25D) {
            chance = 0.09D;
            extraCount = 2;
        } else if (density < 0.35D) {
            chance = 0.10D;
            extraCount = 4;
        } else if (density < 0.45D) {
            chance = 0.16D;
            extraCount = 7;
        } else {
            chance = 0.16D;
            extraCount = serverLevel.getRandom().nextDouble() < 0.5D ? 12 : 8;
        }

        if (serverLevel.getRandom().nextDouble() >= chance) {
            return;
        }

        int cap = Math.max(1, ApocalypseNowBugFixConfig.getMaxPopulationDensityClusterCap());
        BlockPos origin = living.blockPosition();
        if (!serverLevel.hasChunkAt(origin)) {
            return;
        }
        int existing = countNearbyUndead(serverLevel, origin, 32.0D);
        int toSpawn = Math.min(extraCount, cap - existing);
        if (toSpawn <= 0) {
            return;
        }

        // 延后 40 tick 安全分批生成，执行时再次检查区块加载状态与周围密度上限
        ApocalypsenowMod.queueServerWork(40, () -> {
            if (serverLevel.getServer().isStopped() || !serverLevel.hasChunkAt(origin)) {
                return;
            }
            if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
                return;
            }
            int currentExisting = countNearbyUndead(serverLevel, origin, 32.0D);
            int allowed = Math.min(toSpawn, cap - currentExisting);
            if (allowed <= 0) {
                return;
            }
            EntityType<Walker16Entity> walker16Type = ApocalypsenowModEntities.WALKER_16.get();
            for (int i = 0; i < allowed; i++) {
                BlockPos safePos = findSafeSpawnPos(serverLevel, origin, 4);
                if (safePos != null) {
                    spawnDerivedZombie(serverLevel, walker16Type, safePos);
                }
            }
        });
    }

    /**
     * 在 EntityJoinLevelEvent 触发前先写入派生防递归标记，再将僵尸实体加入世界。
     */
    private static <T extends Entity> void spawnDerivedZombie(ServerLevel serverLevel, EntityType<T> entityType, BlockPos pos) {
        POPULATION_SPAWNING.set(Boolean.TRUE);
        try {
            entityType.spawn(serverLevel, null, spawned -> {
                spawned.getPersistentData().putBoolean(TAG_POPULATION_DERIVED, true);
                spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
            }, pos, MobSpawnType.MOB_SUMMONED, false, false);
        } finally {
            POPULATION_SPAWNING.set(Boolean.FALSE);
        }
    }

    /**
     * 统计指定半径内已有亡灵生物数量。
     */
    private static int countNearbyUndead(ServerLevel serverLevel, BlockPos center, double radius) {
        AABB box = new AABB(center).inflate(radius);
        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> e.isAlive() && e.getMobType() == MobType.UNDEAD
        );
        return entities.size();
    }

    /**
     * 在中心点周围寻找两格净空且下方有支撑的安全刷怪坐标，避免把实体塞进实心墙内窒息。
     */
    @Nullable
    private static BlockPos findSafeSpawnPos(ServerLevel serverLevel, BlockPos center, int horizontalRadius) {
        RandomSource random = serverLevel.getRandom();
        for (int attempt = 0; attempt < 10; attempt++) {
            int dx = attempt == 0 ? 0 : random.nextInt(horizontalRadius * 2 + 1) - horizontalRadius;
            int dz = attempt == 0 ? 0 : random.nextInt(horizontalRadius * 2 + 1) - horizontalRadius;
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos candidate = center.offset(dx, dy, dz);
                if (isSafeStandingPos(serverLevel, candidate)) {
                    return candidate;
                }
                if (dy > 0) {
                    BlockPos lower = center.offset(dx, -dy, dz);
                    if (isSafeStandingPos(serverLevel, lower)) {
                        return lower;
                    }
                }
            }
        }
        return isSafeStandingPos(serverLevel, center) ? center : null;
    }

    private static boolean isSafeStandingPos(ServerLevel serverLevel, BlockPos pos) {
        if (!serverLevel.hasChunkAt(pos)) {
            return false;
        }
        BlockState feet = serverLevel.getBlockState(pos);
        BlockState head = serverLevel.getBlockState(pos.above());
        BlockState ground = serverLevel.getBlockState(pos.below());
        return feet.getCollisionShape(serverLevel, pos).isEmpty()
                && head.getCollisionShape(serverLevel, pos.above()).isEmpty()
                && !ground.getCollisionShape(serverLevel, pos.below()).isEmpty()
                && serverLevel.getFluidState(pos).isEmpty();
    }

    // ==================== 4. AI 补齐、军医治疗光环与幸存者交互/受击/掉落 ====================

    /**
     * 为友军军人（Military01 / Military02 / MilitaryMedic）补齐近战攻击与受击反击 AI。
     */
    public static void addMilitaryCombatGoals(Monster mob) {
        if (mob == null) {
            return;
        }
        mob.goalSelector.addGoal(1, new MeleeAttackGoal(mob, 1.2D, true) {
            @Override
            protected double getAttackReachSqr(LivingEntity target) {
                return (double) (this.mob.getBbWidth() * this.mob.getBbWidth() + target.getBbWidth());
            }
        });
        mob.targetSelector.addGoal(1, new HurtByTargetGoal(
                mob,
                Military01Entity.class,
                Military02Entity.class,
                MilitaryMedicEntity.class
        ).setAlertOthers(Military01Entity.class, Military02Entity.class, MilitaryMedicEntity.class));
    }

    /**
     * 为老鼠补齐近战反击 Goal，使其受击后能够真正反击而非原地发呆。
     */
    public static void addRatCombatGoal(PathfinderMob rat) {
        if (rat == null) {
            return;
        }
        rat.goalSelector.addGoal(2, new MeleeAttackGoal(rat, 1.15D, false));
    }

    /**
     * 获取安全的 Rat 环境音效：若 apocalypsenow:rat 未定义，则回退为原版蠹虫环境音效。
     */
    public static SoundEvent getSafeRatAmbientSound() {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("apocalypsenow", "rat"));
        return sound != null ? sound : SoundEvents.SILVERFISH_AMBIENT;
    }

    /**
     * 修复后的军医治疗光环：
     * 1. 仅服务端执行；
     * 2. 每 20 tick 节流一次；
     * 3. 直接查询 LivingEntity（无 stream/sorted 分配），仅治疗玩家与友军 NPC；
     * 4. 给予 60 tick 生命恢复 II，且仅在无效果或剩余时长 < 25 tick 时续期，使生命恢复能够真正跳血。
     */
    public static void tickMilitaryMedicHeal(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameTime() % 20L != 0L) {
            return;
        }
        Vec3 center = new Vec3(x, y, z);
        AABB box = new AABB(center, center).inflate(2.5D);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                box,
                ApocEntityHelper::shouldMilitaryMedicHealTarget
        );
        for (LivingEntity target : targets) {
            MobEffectInstance current = target.getEffect(MobEffects.REGENERATION);
            if (current == null || current.getAmplifier() < 1 || current.getDuration() < 25) {
                target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, false, false));
            }
        }
    }

    private static boolean shouldMilitaryMedicHealTarget(LivingEntity entity) {
        return entity.isAlive() && (entity instanceof Player || isFriendlyNpc(entity));
    }

    /**
     * 幸存者真实受伤后在服务端安全移除警戒状态（仅当确实存在该效果时移除，消除 MCR-21 与 MCR-27）。
     */
    public static void onSurvivorActuallyHurt(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        MobEffect onGuard = ApocalypsenowModMobEffects.ONGUARD.get();
        if (onGuard != null && living.hasEffect(onGuard)) {
            living.removeEffect(onGuard);
        }
    }

    /**
     * 修复后的幸存者右键交互：
     * 1. 服务端权威执行，使用可翻译提示键替代硬编码英文；
     * 2. 交互后自动将幸存者设为持久化，防止玩家招募/设为守卫的幸存者随距离消失。
     */
    public static void executeSurvivorRightClick(@Nullable Entity entity, @Nullable Entity sourceEntity) {
        if (entity == null || sourceEntity == null || entity.level().isClientSide()) {
            return;
        }
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.getPersistentData().putBoolean(TAG_PLAYER_INTERACTED, true);
        }
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        MobEffect onGuard = ApocalypsenowModMobEffects.ONGUARD.get();
        MobEffect walking = ApocalypsenowModMobEffects.WALKING.get();
        if (onGuard != null && living.hasEffect(onGuard)) {
            if (walking != null) {
                living.addEffect(new MobEffectInstance(walking, 60, 1, false, false));
            }
            if (sourceEntity instanceof Player player) {
                player.displayClientMessage(Component.translatable(LANG_KEY_SURVIVOR_WALKING), true);
            }
        } else {
            if (onGuard != null) {
                living.addEffect(new MobEffectInstance(onGuard, 60, 1, false, false));
            }
            if (sourceEntity instanceof Player player) {
                player.displayClientMessage(Component.translatable(LANG_KEY_SURVIVOR_ON_GUARD), true);
            }
        }
    }

    /**
     * 修复后的人肉死亡掉落（供 16 个人类实体 die() 调用）：
     * 仅服务端、检查实体确已死亡、尊重 GameRules.RULE_DOMOBLOOT、支持抢夺附魔。
     */
    public static void dropHumanFleshOnDeath(LivingEntity victim, @Nullable DamageSource source) {
        if (victim == null || !(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!victim.isDeadOrDying()) {
            return;
        }
        int looting = source != null ? ForgeHooks.getLootingLevel(victim, source.getEntity(), source) : 0;
        dropHumanFleshAt(serverLevel, victim.getX(), victim.getY(), victim.getZ(), Math.max(0, looting));
    }

    /**
     * 修复后的通用人肉掉落逻辑（供直接调用 Survivor6EntityDiesProcedure 时兜底）。
     */
    public static void dropHumanFleshAt(@Nullable LevelAccessor world, double x, double y, double z, int lootingLevel) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.HUMAN_FLESH_DROP, true)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        int count = 0;
        if (random.nextDouble() < 0.4D) {
            count += 2;
        }
        if (random.nextDouble() < 0.2D) {
            count += 1;
        }
        if (lootingLevel > 0) {
            if (count > 0) {
                count += random.nextInt(lootingLevel + 1);
            } else if (random.nextDouble() < Math.min(0.6D, 0.2D * lootingLevel)) {
                count = 1;
            }
        }
        if (count > 0) {
            ItemEntity drop = new ItemEntity(
                    serverLevel,
                    x,
                    y,
                    z,
                    new ItemStack(ApocalypsenowModItems.HUMAN_FLESH.get(), count)
            );
            drop.setPickUpDelay(10);
            serverLevel.addFreshEntity(drop);
        }
    }

    // ==================== 5. 投射物、攀岩绳、胡椒喷雾、手雷、燃烧瓶与空投箱 ====================

    /**
     * 攀岩绳命中实体时一次性安全处理：不反弹、不刷物，非创造模式仅掉 1 个绳钩后立即销毁。
     */
    public static void handleClimbingRopeHitEntity(AbstractArrow projectile) {
        if (projectile == null || projectile.level().isClientSide()) {
            return;
        }
        if (projectile.pickup == AbstractArrow.Pickup.ALLOWED) {
            ClimbingropewithhookProjectileHitsLivingEntityProcedure.execute(
                    projectile.level(),
                    projectile.getX(),
                    projectile.getY(),
                    projectile.getZ()
            );
        }
        projectile.pickup = AbstractArrow.Pickup.DISALLOWED;
        projectile.discard();
    }

    /**
     * 设置攀岩绳当前命中是否为创造模式射出（避免放置失败时创造模式刷出绳钩）。
     */
    public static void setRopeCreativeShot(boolean creative) {
        ROPE_CREATIVE_SHOT.set(creative);
    }

    /**
     * 修复后的攀岩绳落地放置（TestProcedure）：
     * 1. 仅服务端执行，消除客户端幽灵方块；
     * 2. 允许 entity == null（发射器可用）；
     * 3. 检查与放置严格在同一侧空气格，绝不覆写基岩、箱子或任何非空气方块。
     */
    public static void executeClimbingRopePlace(@Nullable LevelAccessor world, double x, double y, double z, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos hitPos = BlockPos.containing(x, y, z);
        if (!serverLevel.hasChunkAt(hitPos)) {
            return;
        }

        List<BlockPos> candidates = new ArrayList<>(5);
        // 优先尝试吊挂于命中方块正下方
        candidates.add(hitPos.below());
        if (entity != null) {
            Direction facing = entity.getDirection();
            if (facing.getAxis().isHorizontal()) {
                // 优先放置于面向发射者一侧的空气格，其次背向一侧（检查与放置严格同一坐标）
                candidates.add(hitPos.relative(facing.getOpposite()));
                candidates.add(hitPos.relative(facing));
            }
        }
        // 补充其余水平相邻格（兼容发射器等无主情形）
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos side = hitPos.relative(dir);
            if (!candidates.contains(side)) {
                candidates.add(side);
            }
        }

        for (BlockPos candidate : candidates) {
            if (serverLevel.hasChunkAt(candidate) && serverLevel.getBlockState(candidate).isAir()) {
                serverLevel.setBlock(candidate, ApocalypsenowModBlocks.CLIMBINGROPEHOOK.get().defaultBlockState(), 3);
                playSafeSound(serverLevel, hitPos, "block.wool.place", SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 1.0F, 1.0F);
                return;
            }
        }

        // 四周均无空气格时绝不覆写任何方块，非创造模式安全掉落 1 个绳钩
        if (!Boolean.TRUE.equals(ROPE_CREATIVE_SHOT.get())) {
            ItemEntity drop = new ItemEntity(
                    serverLevel,
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    new ItemStack(ApocalypsenowModItems.CLIMBINGROPEWITHHOOK.get())
            );
            drop.setPickUpDelay(10);
            serverLevel.addFreshEntity(drop);
        }
        playSafeSound(serverLevel, hitPos, "entity.item.break", SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    /**
     * 修复后的胡椒喷雾右键发射：
     * 补齐 setOwner(entity) 使喷雾 100% 生效，设置 Pickup.DISALLOWED 防止污染静态单例。
     */
    public static void executePepperSpray(@Nullable LevelAccessor world, double x, double y, double z, @Nullable Entity entity, ItemStack itemStack) {
        if (entity == null || world == null) {
            return;
        }
        Level level = entity.level();
        if (level.isClientSide()) {
            return;
        }
        SpraypeppergasEntity projectile = new SpraypeppergasEntity(ApocalypsenowModEntities.SPRAYPEPPERGAS.get(), level);
        projectile.setOwner(entity);
        projectile.setBaseDamage(0.0D);
        projectile.setKnockback(0);
        projectile.setSilent(true);
        projectile.pickup = AbstractArrow.Pickup.DISALLOWED;
        projectile.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
        Vec3 look = entity.getLookAngle();
        projectile.shoot(look.x, look.y, look.z, 0.5F, 0.0F);
        level.addFreshEntity(projectile);

        playSafeSound(level, BlockPos.containing(x, y, z), "apocalypsenow:pepperspray", SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5F, 1.0F);

        if (itemStack != null && !itemStack.isEmpty()) {
            boolean isCreative = entity instanceof Player player && player.getAbilities().instabuild;
            if (!isCreative) {
                ServerPlayer serverPlayer = entity instanceof ServerPlayer sp ? sp : null;
                if (itemStack.hurt(1, level.getRandom(), serverPlayer)) {
                    itemStack.shrink(1);
                    itemStack.setDamageValue(0);
                }
            }
        }
    }

    /**
     * 修复后的胡椒喷雾命中生物处理：允许无主射出生效，保护佩戴防毒面具与发射者自身。
     */
    public static void handlePepperGasHit(@Nullable Entity target, @Nullable Entity sourceEntity) {
        if (!(target instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (sourceEntity != null && target == sourceEntity) {
            return;
        }
        MobEffect gasMask = ApocalypsenowModMobEffects.GASMASKEFFECT.get();
        if (gasMask != null && living.hasEffect(gasMask)) {
            return;
        }
        if (!getModConfigBool(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)) {
            return;
        }
        MobEffect pepperEffect = ApocalypsenowModMobEffects.PEPPERSPRAYEFFECT.get();
        if (pepperEffect != null) {
            living.addEffect(new MobEffectInstance(pepperEffect, 360, 1, false, false));
        }
    }

    /**
     * 修复后的土制手雷爆炸逻辑：
     * 1. 允许 entity == null（发射器可用）；
     * 2. 循环中改为伤害爆炸范围内的 LivingEntity（entityiterator），彻底修复隔空反杀投掷者的问题。
     */
    public static void executeImprovisedGrenade(@Nullable LevelAccessor world, double x, double y, double z, @Nullable Entity ignoredOwnerOrTarget) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.explode(null, x, y, z, 2.0F, Level.ExplosionInteraction.TNT);

        Vec3 center = new Vec3(x, y, z);
        AABB box = new AABB(center, center).inflate(4.0D);
        boolean applyBleeding = getModConfigBool(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && getModConfigBool(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true);
        MobEffect bleeding = applyBleeding ? ApocalypsenowModMobEffects.BLEEDING.get() : null;
        DamageSource genericDamage = serverLevel.damageSources().generic();

        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity victim : victims) {
            if (bleeding != null) {
                victim.addEffect(new MobEffectInstance(bleeding, 60, 1, false, false));
            }
            victim.hurt(genericDamage, 3.0F);
        }
    }

    /**
     * 修复后的燃烧瓶效果（3 种燃烧瓶共享）：
     * 1. 仅服务端执行，消除客户端幽灵火；
     * 2. 将致命的 x * 3.0 修正为 x + 3.0，防止远端强载区块；
     * 3. 仅在已加载空气格放火，绝不覆写箱子或基岩；
     * 4. 仅对 LivingEntity 点火，不烧毁地面掉落物。
     */
    public static void executeMolotov(@Nullable LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = BlockPos.containing(x, y, z);
        playSafeSound(serverLevel, origin, "block.glass.break", SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 2.0F, 1.0F);

        RandomSource random = serverLevel.getRandom();
        for (int[] offset : MOLOTOV_FIRE_OFFSETS) {
            BlockPos firePos = BlockPos.containing(x + offset[0], y + 1.0D, z + offset[1]);
            if (serverLevel.hasChunkAt(firePos)
                    && serverLevel.getBlockState(firePos).isAir()
                    && random.nextDouble() < 0.7D) {
                serverLevel.setBlock(firePos, Blocks.FIRE.defaultBlockState(), 3);
            }
        }

        Vec3 center = new Vec3(x, y, z);
        AABB box = new AABB(center, center).inflate(4.5D);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity victim : victims) {
            victim.setSecondsOnFire(20);
        }

        serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 100, 0.01D, 0.01D, 0.01D, 0.7D);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 16, 0.01D, 0.01D, 0.01D, 0.7D);

        ApocalypsenowMod.queueServerWork(5, () -> {
            if (!serverLevel.getServer().isStopped() && serverLevel.hasChunkAt(origin)) {
                serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 100, 0.01D, 0.01D, 0.01D, 0.7D);
            }
        });
    }

    /**
     * 修复后的空投箱落地转换（3 种空投箱共享）：
     * 1. 仅服务端执行；
     * 2. 增加 !entity.isRemoved() 幂等锁并先行 discard()；
     * 3. 校验目标格可替换且不含方块实体/不可破坏方块，绝不覆写基岩或已有箱子。
     */
    public static void handleDropboxLanding(@Nullable LevelAccessor world, double x, double y, double z, @Nullable Entity entity, Block targetBlock) {
        if (entity == null || entity.isRemoved() || !entity.onGround()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || targetBlock == null) {
            return;
        }
        BlockPos basePos = BlockPos.containing(x, y, z);
        if (!serverLevel.hasChunkAt(basePos)) {
            return;
        }

        // 先行标记并移除实体，保证落地逻辑绝对幂等
        entity.discard();

        BlockPos placePos = findSafeDropboxPlacePos(serverLevel, basePos);
        if (placePos != null) {
            serverLevel.setBlock(placePos, targetBlock.defaultBlockState(), 3);
        }
        serverLevel.explode(null, x, y, z, 0.0F, Level.ExplosionInteraction.TNT);
    }

    @Nullable
    private static BlockPos findSafeDropboxPlacePos(ServerLevel serverLevel, BlockPos basePos) {
        for (int dy = 0; dy <= 2; dy++) {
            BlockPos candidate = basePos.above(dy);
            if (!serverLevel.hasChunkAt(candidate)) {
                continue;
            }
            BlockState state = serverLevel.getBlockState(candidate);
            if (state.isAir()) {
                return candidate;
            }
            if (state.canBeReplaced()
                    && !state.hasBlockEntity()
                    && state.getDestroySpeed(serverLevel, candidate) >= 0.0F) {
                return candidate;
            }
        }
        return null;
    }

    private static void playSafeSound(Level level, BlockPos pos, String soundId, SoundEvent fallback, SoundSource source, float volume, float pitch) {
        ResourceLocation id = ResourceLocation.tryParse(soundId);
        SoundEvent sound = id != null ? ForgeRegistries.SOUND_EVENTS.getValue(id) : null;
        if (sound == null) {
            sound = fallback;
        }
        if (sound != null) {
            level.playSound(null, pos, sound, source, volume, pitch);
        }
    }
}
