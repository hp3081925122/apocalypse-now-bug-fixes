package com.hp.apocalypsenowbugfix.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Apocalypse Now Bug Fixes 通用端与客户端分级配置开关。
 * 所有静态读取方法均先判 SPEC.isLoaded()，防止引导期或早期类初始化触发配置未加载异常（MCR-44）。
 */
public final class ApocalypseNowBugFixConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
        COMMON = new Common(commonBuilder);
        COMMON_SPEC = commonBuilder.build();

        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    private ApocalypseNowBugFixConfig() {
    }

    public static final class Common {
        public final ForgeConfigSpec.BooleanValue fixCoreServerAndNetwork;
        public final ForgeConfigSpec.BooleanValue fixContainersAndBlockEntities;
        public final ForgeConfigSpec.BooleanValue fixContainerPlayerLootUnpack;
        public final ForgeConfigSpec.BooleanValue fixBlocksMapsLightingAndTicks;
        public final ForgeConfigSpec.BooleanValue fixEntitySpawningAiAndTracking;
        public final ForgeConfigSpec.BooleanValue enableMilitaryNpcCombatAi;
        public final ForgeConfigSpec.BooleanValue fixDungeonSpawnerWeightDilution;
        public final ForgeConfigSpec.IntValue maxHordeBurstSpawns;
        public final ForgeConfigSpec.IntValue maxPopulationDensityClusterCap;
        public final ForgeConfigSpec.BooleanValue fixProjectilesAndExplosives;
        public final ForgeConfigSpec.BooleanValue fixMedicalPotionsAndCombat;
        public final ForgeConfigSpec.BooleanValue fixItemsDupesAndProcedures;

        private Common(ForgeConfigSpec.Builder builder) {
            builder.push("core_and_containers");
            fixCoreServerAndNetwork = builder
                    .comment("修复物理专服 Curios 渲染注册崩溃、延迟队列 workQueue、启动并发与按键网络包越权/空指针（MCR-01/02/03/05）。")
                    .define("fixCoreServerAndNetwork", true);
            fixContainersAndBlockEntities = builder
                    .comment("修复全部 27 个容器菜单的 stillValid/moveItemStackTo/重复音效 与 68 个方块实体能力泄漏/伪容器漏斗吞物（MCR-11/13/61）。")
                    .define("fixContainersAndBlockEntities", true);
            fixContainerPlayerLootUnpack = builder
                    .comment("打开模组结构容器（保险箱、空投箱、货架等）时自动传入玩家调用 unpackLootTable，确保正确按玩家幸运生成战利品。")
                    .define("fixContainerPlayerLootUnpack", true);
            builder.pop();

            builder.push("blocks_and_maps");
            fixBlocksMapsLightingAndTicks = builder
                    .comment("补齐 197 个方块地图色、修复 60 处光照/遮挡、消除 31 个空转自调度方块并修复陷阱/油桶/电网双端与误伤缺陷（MCR-07/09/10/12）。")
                    .define("fixBlocksMapsLightingAndTicks", true);
            builder.pop();

            builder.push("entities_and_spawning");
            fixEntitySpawningAiAndTracking = builder
                    .comment("修复 60 种僵尸空气自发光判错无视火把/白天、跨维度暴刷、111 实体超大追踪半径、幸存者/军人持久化锁池、尸潮/密度刷怪核爆与战利品抢夺（MCR-14/15/17/36/40）。")
                    .define("fixEntitySpawningAiAndTracking", true);
            enableMilitaryNpcCombatAi = builder
                    .comment("为友军军人（Military01/02/Medic）补齐近战攻击与反击 AI，并修复军医治疗光环 20t 重置不跳血问题。")
                    .define("enableMilitaryNpcCombatAi", true);
            fixDungeonSpawnerWeightDilution = builder
                    .comment("收敛 55 种僵尸向原版地牢刷怪笼注入 9,900 总权重（稀释原版刷怪笼至 3.88%）的问题。")
                    .define("fixDungeonSpawnerWeightDilution", true);
            maxHordeBurstSpawns = builder
                    .comment("单次尸潮（Horde1~5）触发的额外生成上限（防止单次硬刷 168 只卡服）。")
                    .defineInRange("maxHordeBurstSpawns", 24, 4, 168);
            maxPopulationDensityClusterCap = builder
                    .comment("PopulationDensity 生效时单次实体周围 32 格内同类最大密度上限（并阻止派生行尸递归再触发）。")
                    .defineInRange("maxPopulationDensityClusterCap", 16, 4, 64);
            fixProjectilesAndExplosives = builder
                    .comment("修复全部 18 种投射物单例隐形/反弹刷攀岩绳/胡椒喷雾无主瘫痪/土制手雷自伤/燃烧瓶 x*3 远区块加载与空投箱落地覆盖方块（MCR-18/19/33）。")
                    .define("fixProjectilesAndExplosives", true);
            builder.pop();

            builder.push("medical_items_and_procedures");
            fixMedicalPotionsAndCombat = builder
                    .comment("修复抓伤/夜视/行走等 14 个药水触发 CME 崩服（/effect clear 与喝牛奶）、尸变 24000t 队列雪崩、医疗链反转（止痛药满血/针线流血/绷带致感染）与事件监听缺陷（MCR-25/27/55）。")
                    .define("fixMedicalPotionsAndCombat", true);
            fixItemsDupesAndProcedures = builder
                    .comment("修复家具扳手货架零成本刷物、平底锅空音效崩服、熟泡面无法食用、82 件 0 挖速物品、23 件合成保留物品清空附魔/改名/NBT 及无视 Unbreakable、工具扣错目标耐久、先扣物后加空气冷却与 8 处进度 NPE（MCR-23/31/35/43/62/66）。")
                    .define("fixItemsDupesAndProcedures", true);
            builder.pop();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue fixClientRenderCachingAndOverlays;
        public final ForgeConfigSpec.BooleanValue enableClientLocalizationFixes;

        private Client(ForgeConfigSpec.Builder builder) {
            builder.push("rendering_and_ui");
            fixClientRenderCachingAndOverlays = builder
                    .comment("缓存全部 87 个 3D 盔甲每帧 bakeLayer（393 处）与 93 个实体渲染器纹理分配，修复 3 个 HUD 覆盖层空转 GL 切换与 Curios 隐身渲染（MCR-37/39）。")
                    .define("fixClientRenderCachingAndOverlays", true);
            enableClientLocalizationFixes = builder
                    .comment("将 96 个物品硬编码英文 Tooltip、方块实体容器标题与动作栏提示转为标准可翻译键，配合内置覆盖包完整中英文显示（MCR-43）。")
                    .define("enableClientLocalizationFixes", true);
            builder.pop();
        }
    }

    public static boolean isCoreAndServerFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixCoreServerAndNetwork.get();
    }

    public static boolean isContainerAndBlockEntityFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixContainersAndBlockEntities.get();
    }

    public static boolean isContainerPlayerLootUnpackEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixContainerPlayerLootUnpack.get();
    }

    public static boolean isBlockAndMapFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixBlocksMapsLightingAndTicks.get();
    }

    public static boolean isEntitySpawningAndAiFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixEntitySpawningAiAndTracking.get();
    }

    public static boolean isMilitaryNpcAiFixEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.enableMilitaryNpcCombatAi.get();
    }

    public static boolean isFixDungeonSpawnerDilutionEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixDungeonSpawnerWeightDilution.get();
    }

    public static int getMaxHordeBurstSpawns() {
        return COMMON_SPEC.isLoaded() ? COMMON.maxHordeBurstSpawns.get() : 24;
    }

    public static int getMaxPopulationDensityClusterCap() {
        return COMMON_SPEC.isLoaded() ? COMMON.maxPopulationDensityClusterCap.get() : 16;
    }

    public static boolean isProjectileAndExplosiveFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixProjectilesAndExplosives.get();
    }

    public static boolean isMedicalPotionAndCombatFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixMedicalPotionsAndCombat.get();
    }

    public static boolean isItemAndProcedureFixesEnabled() {
        return !COMMON_SPEC.isLoaded() || COMMON.fixItemsDupesAndProcedures.get();
    }

    public static boolean isClientRenderCacheEnabled() {
        return !CLIENT_SPEC.isLoaded() || CLIENT.fixClientRenderCachingAndOverlays.get();
    }

    public static boolean isClientLocalizationEnabled() {
        return !CLIENT_SPEC.isLoaded() || CLIENT.enableClientLocalizationFixes.get();
    }
}
