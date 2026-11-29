package com.hp.apocalypsenowbugfix.helper;

import com.hp.apocalypsenowbugfix.ApocalypseNowBugFixMod;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.mixin.block.BlockBehaviourPropertiesAccessor;
import net.mcreator.apocalypsenow.configuration.ApocalypsenowconfigurationConfiguration;
import net.mcreator.apocalypsenow.init.ApocalypsenowModBlocks;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.init.ApocalypsenowModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 末日降临方块相关修复的统一辅助类（严格遵守 MCR-44，所有静态映射表与公共方法均集中于此）。
 * 覆盖：197 个可见方块地图色补齐（MCR-07）、60 处光照/遮挡修复（MCR-09）、
 * 31 个空转自调度与 2 个死刻方块治理（MCR-10）、陷阱/电网/油桶/雨水收集器交互与双端防撕裂（MCR-12/MCR-32/MCR-35）。
 */
public final class ApocBlockHelper {
    public static final String APOC_BLOCK_PACKAGE_PREFIX = "net.mcreator.apocalypsenow.block.";

    /**
     * 危险方块同刻去重分组常量：尖刺与铁丝网类。
     */
    public static final int HAZARD_SPIKE = 0;

    /**
     * 危险方块同刻去重分组常量：电网类。
     */
    public static final int HAZARD_ELECTRIC = 1;

    /**
     * 危险方块同刻去重分组常量：已触发捕兽夹。
     */
    public static final int HAZARD_BEARTRAP = 2;

    /**
     * 与原版方块属性默认实现一致的红石传导谓词。
     */
    public static final BlockBehaviour.StatePredicate DEFAULT_REDSTONE_CONDUCTOR =
            (state, level, pos) -> state.isCollisionShapeFullBlock(level, pos);

    /**
     * 与原版方块属性默认实现一致的窒息与视线遮挡谓词。
     */
    public static final BlockBehaviour.StatePredicate DEFAULT_SUFFOCATING =
            (state, level, pos) -> state.blocksMotion() && state.isCollisionShapeFullBlock(level, pos);

    /**
     * 197 个缺失地图色可见方块的映射表（键为全限定类名）。
     */
    private static final Map<String, MapColor> CLASS_MAP_COLORS = new HashMap<>(256);

    /**
     * 197 个缺失地图色可见方块的映射表（键为注册路径，用于注册表兜底查询）。
     */
    private static final Map<String, MapColor> PATH_MAP_COLORS = new HashMap<>(256);

    /**
     * 46 个误加无遮挡与非红石传导的不透明完整立方体类名集合（不含未设无遮挡的炸药桶）。
     */
    private static final Set<String> SOLID_OPAQUE_RESTORE_OCCLUSION = new HashSet<>(64);

    /**
     * 11 个缺失无遮挡标记的铁栏杆派生方块类名集合。
     */
    private static final Set<String> IRON_BARS_NEED_NO_OCCLUSION = new HashSet<>(16);

    /**
     * 煤气罐与炸药桶明火引爆防重入倒计时表（按维度与坐标记录预计引爆的游戏刻）。
     */
    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> EXPLOSIVE_FUSE_DEADLINES = new HashMap<>();

    /**
     * 实体在同游戏刻内已结算危险方块的去重记录（按组分别维护，避免实体内部与踩踏双重扣血）。
     */
    private static final WeakHashMap<Entity, Long> LAST_SPIKE_TICK = new WeakHashMap<>();
    private static final WeakHashMap<Entity, Long> LAST_ELECTRIC_TICK = new WeakHashMap<>();
    private static final WeakHashMap<Entity, Long> LAST_BEARTRAP_TICK = new WeakHashMap<>();

    private static final ResourceLocation BEARTRAP_SOUND_ID = new ResourceLocation("apocalypsenow", "beartrap");

    private static boolean stopHookRegistered;

    static {
        // 全部 197 个缺失地图色的可见方块（经全量模型与贴图核实，不含已有沙色的 3 个沙袋方块）
        registerMapColor("AcaciaPlanksStashBlock", "acacia_planks_stash", MapColor.TERRACOTTA_ORANGE);
        registerMapColor("AcaciacrateBlock", "acacia_crate", MapColor.PODZOL);
        registerMapColor("AcacialogspikeBlock", "acacia_log_spike", MapColor.TERRACOTTA_PINK);
        registerMapColor("ApartmentdoorBlock", "apartment_door", MapColor.COLOR_BROWN);
        registerMapColor("BarbewireBlock", "barbed_wire", MapColor.METAL);
        registerMapColor("BeartrapBlock", "bear_trap", MapColor.DEEPSLATE);
        registerMapColor("BeartrapactivatedBlock", "beartrapactivated", MapColor.DEEPSLATE);
        registerMapColor("BeartrapneutralBlock", "beartrapneutral", MapColor.DEEPSLATE);
        registerMapColor("BirchPlanksStashBlock", "birch_planks_stash", MapColor.RAW_IRON);
        registerMapColor("BirchcrateBlock", "birch_crate", MapColor.WOOD);
        registerMapColor("BirchlogspikeBlock", "birch_log_spike", MapColor.RAW_IRON);
        registerMapColor("BlackConcreteBricksBlock", "black_concrete_bricks", MapColor.COLOR_BLACK);
        registerMapColor("BlackpetrolbarrelBlock", "black_petrol_barrel", MapColor.COLOR_BLACK);
        registerMapColor("BlueConcreteBricksBlock", "blue_concrete_bricks", MapColor.COLOR_BLUE);
        registerMapColor("BluepetrolbarrelBlock", "blue_petrol_barrel", MapColor.COLOR_BLUE);
        registerMapColor("BrokenPlasmaTvBlock", "broken_plasma_tv", MapColor.COLOR_BLACK);
        registerMapColor("BrokenTvBlock", "broken_tv", MapColor.TERRACOTTA_RED);
        registerMapColor("BrokenoldradioBlock", "brokenoldradio", MapColor.TERRACOTTA_ORANGE);
        registerMapColor("BrokenpremiunradioBlock", "brokenpremiunradio", MapColor.COLOR_RED);
        registerMapColor("BrownConcreteBricksBlock", "brown_concrete_bricks", MapColor.COLOR_BROWN);
        registerMapColor("BrownpetrolbarrelBlock", "brown_petrol_barrel", MapColor.COLOR_BROWN);
        registerMapColor("BunkertrapdoorBlock", "bunker_hatch", MapColor.TERRACOTTA_GRAY);
        registerMapColor("CarboardboxBlock", "cardboard_box", MapColor.TERRACOTTA_BROWN);
        registerMapColor("CherryPlanksStashBlock", "cherry_planks_stash", MapColor.TERRACOTTA_WHITE);
        registerMapColor("CherrycrateBlock", "cherry_crate", MapColor.TERRACOTTA_LIGHT_GRAY);
        registerMapColor("CherrylogspikeBlock", "cherry_log_spike", MapColor.RAW_IRON);
        registerMapColor("ClaymoreBlock", "tripwire_bomb", MapColor.TERRACOTTA_GREEN);
        registerMapColor("ClimbingRopeBlock", "climbing_rope", MapColor.COLOR_BLUE);
        registerMapColor("ClimbingropeextensionBlock", "climbingropeextension", MapColor.COLOR_BLUE);
        registerMapColor("ClimbingropehookBlock", "climbingropehook", MapColor.COLOR_BLUE);
        registerMapColor("CokevendingmachineBlock", "coke_vending_machine", MapColor.COLOR_BLACK);
        registerMapColor("ConcretbarrierBlock", "concrete_barrier", MapColor.TERRACOTTA_CYAN);
        registerMapColor("ConcretbarrierwhiteBlock", "lined_concrete_barrier", MapColor.WOOL);
        registerMapColor("ConcretbricksBlock", "concrete_bricks", MapColor.STONE);
        registerMapColor("ConstructionbarricadeBlock", "construction_barricade", MapColor.TERRACOTTA_CYAN);
        registerMapColor("CorpseclothBlock", "corpsecloth", MapColor.WOOL);
        registerMapColor("CorpsesackBlock", "corpsesack", MapColor.COLOR_BLACK);
        registerMapColor("CrossBlock", "cross", MapColor.COLOR_BROWN);
        registerMapColor("CyanconcretebricksBlock", "cyanconcretebricks", MapColor.COLOR_CYAN);
        registerMapColor("CyanpetrolbarrelBlock", "cyan_petrol_barrel", MapColor.COLOR_CYAN);
        registerMapColor("DarkPlanksStashBlock", "dark_planks_stash", MapColor.TERRACOTTA_GRAY);
        registerMapColor("DarkcrateBlock", "dark_crate", MapColor.TERRACOTTA_BROWN);
        registerMapColor("DarklogspikeBlock", "dark_log_spike", MapColor.TERRACOTTA_BROWN);
        registerMapColor("DesertmilitarystorageBlock", "desert_military_storage", MapColor.RAW_IRON);
        registerMapColor("DropboxcommonBlock", "dropboxcommon", MapColor.COLOR_RED);
        registerMapColor("ElectricDoorBlock", "electric_door", MapColor.COLOR_GRAY);
        registerMapColor("EletricfenceBlock", "electric_fence", MapColor.PODZOL);
        registerMapColor("EletricfencesignBlock", "eletricfencesign", MapColor.TERRACOTTA_ORANGE);
        registerMapColor("EmptymarketshelvesBlock", "empty_market_shelves", MapColor.WOOL);
        registerMapColor("ExplosiveBarrelBlock", "explosive_barrel", MapColor.NETHER);
        registerMapColor("GascanisterBlock", "gas_canister", MapColor.WOOL);
        registerMapColor("GlassSpikesBlock", "glass_spikes", MapColor.DIRT);
        registerMapColor("GlassdoorBlock", "glass_door", MapColor.WOOL);
        registerMapColor("GravestoneBlock", "gravestone", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("GraypetrolbarrelBlock", "gray_petrol_barrel", MapColor.COLOR_GRAY);
        registerMapColor("GreenConcretebricksBlock", "green_concretebricks", MapColor.COLOR_GREEN);
        registerMapColor("GreenpetrolbarrelBlock", "green_petrol_barrel", MapColor.COLOR_GREEN);
        registerMapColor("HighvaluemoneyblockBlock", "highvaluemoneyblock", MapColor.COLOR_GREEN);
        registerMapColor("HospitalDoorBlock", "hospital_door", MapColor.COLOR_CYAN);
        registerMapColor("IceBlock", "ice", MapColor.ICE);
        registerMapColor("IroncrateBlock", "ironcrate", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("IrongridBlock", "iron_grid", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("IrongriddoorBlock", "iron_grid_door", MapColor.TERRACOTTA_LIGHT_BLUE);
        registerMapColor("IronladderBlock", "iron_ladder", MapColor.COLOR_GRAY);
        registerMapColor("IronlockerBlock", "iron_locker", MapColor.STONE);
        registerMapColor("IronplateBlock", "iron_plate", MapColor.WOOL);
        registerMapColor("IronsafeBlock", "safe", MapColor.METAL);
        registerMapColor("IronwindowBlock", "iron_window", MapColor.TERRACOTTA_GRAY);
        registerMapColor("JunglePlanksStashBlock", "jungle_planks_stash", MapColor.DIRT);
        registerMapColor("JunglecrateBlock", "jungle_crate", MapColor.DIRT);
        registerMapColor("JunglelogspikeBlock", "jungle_log_spike", MapColor.DIRT);
        registerMapColor("LandmineBlock", "land_mine", MapColor.COLOR_BLACK);
        registerMapColor("LargegascanisterBlock", "large_gas_canister", MapColor.COLOR_ORANGE);
        registerMapColor("LargeshelvesBlock", "large_shelves", MapColor.RAW_IRON);
        registerMapColor("LargeshelvesfillBlock", "large_shelves_fill", MapColor.RAW_IRON);
        registerMapColor("LeavesTrapBlock", "leaves_trap", MapColor.PLANT);
        registerMapColor("LightBlueconcretebricksBlock", "light_blueconcretebricks", MapColor.COLOR_LIGHT_BLUE);
        registerMapColor("LightGrayConcreteBricksBlock", "light_gray_concrete_bricks", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("LightbluepetrolbarrelBlock", "light_blue_petrol_barrel", MapColor.COLOR_LIGHT_BLUE);
        registerMapColor("LigthgraypetrolbarrelBlock", "ligth_gray_petrol_barrel", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("LimeConcreteBricksBlock", "lime_concrete_bricks", MapColor.COLOR_LIGHT_GREEN);
        registerMapColor("LimepetrolbarrelBlock", "lime_petrol_barrel", MapColor.COLOR_LIGHT_GREEN);
        registerMapColor("LogwithstoneBlock", "log_with_stone", MapColor.COLOR_BROWN);
        registerMapColor("MagazineBoxesBlock", "magazine_boxes", MapColor.STONE);
        registerMapColor("MagentaconcretebricksBlock", "magentaconcretebricks", MapColor.COLOR_MAGENTA);
        registerMapColor("MagentapetrolbarrelBlock", "magenta_petrol_barrel", MapColor.COLOR_MAGENTA);
        registerMapColor("MangrovePlanksStashBlock", "mangrove_planks_stash", MapColor.TERRACOTTA_RED);
        registerMapColor("MangrovecrateBlock", "mangrove_crate", MapColor.TERRACOTTA_RED);
        registerMapColor("MangrovelogspikeBlock", "mangrove_log_spike", MapColor.TERRACOTTA_RED);
        registerMapColor("MarketfridgeBlock", "marketfridge", MapColor.WOOL);
        registerMapColor("MarketshelvesBlock", "market_shelves", MapColor.WOOL);
        registerMapColor("MechanicsToolChestBlock", "mechanics_tool_chest", MapColor.TERRACOTTA_GRAY);
        registerMapColor("MedicalBoxBlock", "medical_box", MapColor.TERRACOTTA_BROWN);
        registerMapColor("MedicalStorageBlock", "medical_storage", MapColor.WOOL);
        registerMapColor("MedicalairdropboxBlock", "medicalairdropbox", MapColor.COLOR_ORANGE);
        registerMapColor("MedicineboxesBlock", "medicine_boxes", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("MetalShelvesBlock", "metal_shelves", MapColor.TERRACOTTA_BROWN);
        registerMapColor("MetalShevelstwoBlock", "metal_shelvels_two", MapColor.TERRACOTTA_BROWN);
        registerMapColor("MetalbarsBlock", "metal_bars", MapColor.DEEPSLATE);
        registerMapColor("MetalshelvesfiveBlock", "metalshelvesfive", MapColor.COLOR_GRAY);
        registerMapColor("MetalshelvesoneBlock", "metalshelvesone", MapColor.TERRACOTTA_BROWN);
        registerMapColor("MetalshelvesthreeBlock", "metal_shelves_three", MapColor.TERRACOTTA_BROWN);
        registerMapColor("MetelshelvesfourBlock", "metelshelvesfour", MapColor.COLOR_GRAY);
        registerMapColor("MilitaryairdropBlock", "militaryairdrop", MapColor.TERRACOTTA_GREEN);
        registerMapColor("MilitaryboxBlock", "military_crate", MapColor.COLOR_GREEN);
        registerMapColor("MilitarycommunicationradioBlock", "military_communication_radio", MapColor.TERRACOTTA_CYAN);
        registerMapColor("MilitarydoorBlock", "military_door", MapColor.TERRACOTTA_GREEN);
        registerMapColor("MilitarystorageBlock", "military_storage", MapColor.DEEPSLATE);
        registerMapColor("MoneyblockBlock", "money_block", MapColor.COLOR_GREEN);
        registerMapColor("MossbricksBlock", "mossbricks", MapColor.WOOD);
        registerMapColor("MossbrickslabBlock", "mossbrickslab", MapColor.WOOD);
        registerMapColor("MossbrickwallBlock", "mossbrickwall", MapColor.WOOD);
        registerMapColor("MosstairsBlock", "mosstairs", MapColor.WOOD);
        registerMapColor("OakPlanksStashBlock", "oak_planks_stash", MapColor.WOOD);
        registerMapColor("OaklogspikeBlock", "oak_log_spike", MapColor.DIRT);
        registerMapColor("OrangeConcreteBricksBlock", "orange_concrete_bricks", MapColor.COLOR_ORANGE);
        registerMapColor("OrangepetrolbarrelBlock", "orange_petrol_barrel", MapColor.COLOR_ORANGE);
        registerMapColor("PackofcannedbeansBlock", "pack_of_canned_beans", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedbeetrootBlock", "pack_of_canned_beetroot", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedcarrotsBlock", "pack_of_canned_carrots", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedchilieBlock", "pack_of_canned_chilie", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedcornBlock", "pack_of_canned_corn", MapColor.COLOR_GRAY);
        registerMapColor("PackofcanneddogsfoodBlock", "pack_of_canned_dogs_food", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedfishBlock", "pack_of_canned_fish", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedfoodBlock", "pack_of_canned_food", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedmelonBlock", "pack_of_canned_melon", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedporkBlock", "pack_of_canned_pork", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedrabbitsoupBlock", "pack_of_canned_rabbit_soup", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedsoupBlock", "pack_of_canned_soup", MapColor.COLOR_GRAY);
        registerMapColor("PackofcannedstawberryBlock", "pack_of_canned_strawberry", MapColor.COLOR_GRAY);
        registerMapColor("PackofmilkboxesBlock", "pack_of_milk_boxes", MapColor.COLOR_CYAN);
        registerMapColor("PalletBlock", "pallet", MapColor.RAW_IRON);
        registerMapColor("PalletSlabBlock", "pallet_slab", MapColor.RAW_IRON);
        registerMapColor("PalletStorageBlock", "pallet_storage", MapColor.RAW_IRON);
        registerMapColor("PaperstrashBlock", "paperstrash", MapColor.METAL);
        registerMapColor("Paperstrashvariant2Block", "paperstrashvariant_2", MapColor.METAL);
        registerMapColor("Papersvariant2Block", "papersvariant_2", MapColor.DEEPSLATE);
        registerMapColor("PapertrashBlock", "papertrash", MapColor.RAW_IRON);
        registerMapColor("PapertrashvariantBlock", "papertrashvariant", MapColor.DIRT);
        registerMapColor("PetrolbarrelBlock", "petrol_barrel", MapColor.COLOR_RED);
        registerMapColor("PileoftiresBlock", "pile_of_tires", MapColor.COLOR_BLACK);
        registerMapColor("PinkConcreteBricksBlock", "pink_concrete_bricks", MapColor.COLOR_PINK);
        registerMapColor("PinkpetrolbarrelBlock", "pink_petrol_barrel", MapColor.COLOR_PINK);
        registerMapColor("PlanedoorBlock", "plane_door", MapColor.TERRACOTTA_LIGHT_BLUE);
        registerMapColor("PlankDoorBlock", "plank_door", MapColor.COLOR_ORANGE);
        registerMapColor("PlanksABlock", "planks_a", MapColor.RAW_IRON);
        registerMapColor("PlanksbBlock", "planksb", MapColor.RAW_IRON);
        registerMapColor("PlankscBlock", "planksc", MapColor.RAW_IRON);
        registerMapColor("PlanksdBlock", "planksd", MapColor.RAW_IRON);
        registerMapColor("PlankseBlock", "plankse", MapColor.RAW_IRON);
        registerMapColor("PorpsivendingmachineBlock", "porpsi_vending_machine", MapColor.COLOR_BLACK);
        registerMapColor("PrisondoorBlock", "prison_door", MapColor.TERRACOTTA_GRAY);
        registerMapColor("ProtectiongridBlock", "protection_grid", MapColor.COLOR_GRAY);
        registerMapColor("PurpleConcreteBricksBlock", "purple_concrete_bricks", MapColor.COLOR_PURPLE);
        registerMapColor("PurplepetrolbarrelBlock", "purple_petrol_barrel", MapColor.COLOR_PURPLE);
        registerMapColor("RainCollectorBlock", "rain_collector", MapColor.TERRACOTTA_GRAY);
        registerMapColor("RainCollectorFullBlock", "rain_collector_full", MapColor.COLOR_GRAY);
        registerMapColor("RedconcretebricksBlock", "redconcretebricks", MapColor.COLOR_RED);
        registerMapColor("RedpetrolbarrelBlock", "red_petrol_barrel", MapColor.COLOR_RED);
        registerMapColor("ReiforceddoorBlock", "reinforced_door", MapColor.TERRACOTTA_GRAY);
        registerMapColor("ReiforcedwooddoorBlock", "reinforced_wooden_door", MapColor.DIRT);
        registerMapColor("RockpileBlock", "rockpile", MapColor.STONE);
        registerMapColor("RopeBlock", "rope", MapColor.TERRACOTTA_ORANGE);
        registerMapColor("RopeextensionBlock", "ropeextension", MapColor.TERRACOTTA_ORANGE);
        registerMapColor("SandbagbarrierBlock", "sandbagbarrier", MapColor.SAND);
        registerMapColor("ScrapmetalblockBlock", "scrap_metal_block", MapColor.COLOR_BROWN);
        registerMapColor("SedexboxBlock", "sedexbox", MapColor.WOOL);
        registerMapColor("SewageHatchBlock", "sewage_hatch", MapColor.TERRACOTTA_GRAY);
        registerMapColor("SpikebarrierBlock", "spike_barrier", MapColor.TERRACOTTA_YELLOW);
        registerMapColor("SpikefenceBlock", "spikefence", MapColor.WOOD);
        registerMapColor("SpikefenceturnBlock", "spikefenceturn", MapColor.WOOD);
        registerMapColor("SpikelogBlock", "spike_log", MapColor.WOOD);
        registerMapColor("SpikesBlock", "spikes", MapColor.TERRACOTTA_LIGHT_BLUE);
        registerMapColor("SpikeswallBlock", "spikeswall", MapColor.TERRACOTTA_YELLOW);
        registerMapColor("SprucePlanksStashBlock", "spruce_planks_stash", MapColor.COLOR_BROWN);
        registerMapColor("SprucecrateBlock", "spruce_crate", MapColor.PODZOL);
        registerMapColor("SprucelogspikeBlock", "spruce_log_spike", MapColor.PODZOL);
        registerMapColor("TanktrapBlock", "tank_trap", MapColor.COLOR_BLACK);
        registerMapColor("ToxicwastebarrelBlock", "toxic_waste_barrel", MapColor.TERRACOTTA_YELLOW);
        registerMapColor("TrafficbarricadeBlock", "traffic_barricade", MapColor.QUARTZ);
        registerMapColor("TrashbagBlock", "trashbag", MapColor.COLOR_BLACK);
        registerMapColor("TrashbagblueplasticBlock", "trashbagblueplastic", MapColor.DIAMOND);
        registerMapColor("Trashcan1Block", "trashcan_1", MapColor.TERRACOTTA_GRAY);
        registerMapColor("TrashcanBlock", "trash_bin", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("TrashcannBlock", "trashcann", MapColor.TERRACOTTA_GREEN);
        registerMapColor("VentBlock", "vent", MapColor.METAL);
        registerMapColor("VentblockBlock", "ventblock", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("VentcoverBlock", "ventcover", MapColor.COLOR_LIGHT_GRAY);
        registerMapColor("VententranceBlock", "vent_entrance", MapColor.METAL);
        registerMapColor("VentturnBlock", "vent_turn", MapColor.METAL);
        registerMapColor("WashingmachineBlock", "washing_machine", MapColor.WOOL);
        registerMapColor("WhiteConcreteBricksBlock", "white_concrete_bricks", MapColor.SNOW);
        registerMapColor("WhitepetrolbarrelBlock", "white_petrol_barrel", MapColor.SNOW);
        registerMapColor("WirefenceBlock", "wire_fence", MapColor.DEEPSLATE);
        registerMapColor("WoodencrateBlock", "wooden_crate", MapColor.WOOD);
        registerMapColor("YellowConcreteBricksBlock", "yellow_concrete_bricks", MapColor.COLOR_YELLOW);
        registerMapColor("YellowpetrolbarrelBlock", "yellow_petrol_barrel", MapColor.COLOR_YELLOW);

        // 46 个误加无遮挡与非红石传导的完全不透明立方体
        registerSolidRestoreOcclusion(
                "AcaciacrateBlock",
                "BirchcrateBlock",
                "BlackConcreteBricksBlock",
                "BlackpetrolbarrelBlock",
                "BlueConcreteBricksBlock",
                "BluepetrolbarrelBlock",
                "BrownConcreteBricksBlock",
                "BrownpetrolbarrelBlock",
                "CherrycrateBlock",
                "ConcretbricksBlock",
                "CyanconcretebricksBlock",
                "CyanpetrolbarrelBlock",
                "DarkcrateBlock",
                "GraypetrolbarrelBlock",
                "GreenConcretebricksBlock",
                "GreenpetrolbarrelBlock",
                "IroncrateBlock",
                "JunglecrateBlock",
                "LightBlueconcretebricksBlock",
                "LightGrayConcreteBricksBlock",
                "LightbluepetrolbarrelBlock",
                "LigthgraypetrolbarrelBlock",
                "LimeConcreteBricksBlock",
                "LimepetrolbarrelBlock",
                "LogwithstoneBlock",
                "MagentaconcretebricksBlock",
                "MagentapetrolbarrelBlock",
                "MangrovecrateBlock",
                "OrangeConcreteBricksBlock",
                "OrangepetrolbarrelBlock",
                "PetrolbarrelBlock",
                "PinkConcreteBricksBlock",
                "PinkpetrolbarrelBlock",
                "PurpleConcreteBricksBlock",
                "PurplepetrolbarrelBlock",
                "RainCollectorBlock",
                "RainCollectorFullBlock",
                "RedconcretebricksBlock",
                "RedpetrolbarrelBlock",
                "SprucecrateBlock",
                "ToxicwastebarrelBlock",
                "WhiteConcreteBricksBlock",
                "WhitepetrolbarrelBlock",
                "WoodencrateBlock",
                "YellowConcreteBricksBlock",
                "YellowpetrolbarrelBlock"
        );

        // 11 个缺失无遮挡标记的铁栏杆派生方块
        registerIronBarsNoOcclusion(
                "ClimbingRopeBlock",
                "ClimbingropeextensionBlock",
                "ClimbingropehookBlock",
                "EletricfenceBlock",
                "EletricfencesignBlock",
                "IrongridBlock",
                "IronwindowBlock",
                "ProtectiongridBlock",
                "RopeBlock",
                "RopeextensionBlock",
                "WirefenceBlock"
        );
    }

    private ApocBlockHelper() {
    }

    private static void registerMapColor(String simpleClassName, String regPath, MapColor color) {
        CLASS_MAP_COLORS.put(APOC_BLOCK_PACKAGE_PREFIX + simpleClassName, color);
        PATH_MAP_COLORS.put(regPath, color);
    }

    private static void registerSolidRestoreOcclusion(String... simpleClassNames) {
        for (String name : simpleClassNames) {
            SOLID_OPAQUE_RESTORE_OCCLUSION.add(APOC_BLOCK_PACKAGE_PREFIX + name);
        }
    }

    private static void registerIronBarsNoOcclusion(String... simpleClassNames) {
        for (String name : simpleClassNames) {
            IRON_BARS_NEED_NO_OCCLUSION.add(APOC_BLOCK_PACKAGE_PREFIX + name);
        }
    }

    private static void ensureStopHookRegistered() {
        if (!stopHookRegistered) {
            stopHookRegistered = true;
            ApocalypseNowBugFixMod.registerServerStopHook(ApocBlockHelper::clearRuntimeCaches);
        }
    }

    /**
     * 服务端停止时清理所有运行时临时表，防止切换存档残留状态或持有已卸载维度引用。
     */
    public static void clearRuntimeCaches() {
        EXPLOSIVE_FUSE_DEADLINES.clear();
        LAST_SPIKE_TICK.clear();
        LAST_ELECTRIC_TICK.clear();
        LAST_BEARTRAP_TICK.clear();
    }

    /**
     * 在原版方块基类构造尾声修补属性：注入地图色、为 11 个栏杆补无遮挡、为 46 个实心块恢复遮挡与红石传导。
     */
    public static void patchBlockPropertiesOnInit(String className, BlockBehaviour.Properties properties) {
        if (className == null || properties == null || !className.startsWith(APOC_BLOCK_PACKAGE_PREFIX)) {
            return;
        }
        MapColor mapColor = CLASS_MAP_COLORS.get(className);
        if (mapColor != null) {
            properties.mapColor(mapColor);
        }
        if (IRON_BARS_NEED_NO_OCCLUSION.contains(className)) {
            properties.noOcclusion();
        } else if (SOLID_OPAQUE_RESTORE_OCCLUSION.contains(className)) {
            BlockBehaviourPropertiesAccessor accessor = (BlockBehaviourPropertiesAccessor) (Object) properties;
            accessor.apocbf$setCanOcclude(true);
            accessor.apocbf$setIsRedstoneConductor(DEFAULT_REDSTONE_CONDUCTOR);
            accessor.apocbf$setIsSuffocating(DEFAULT_SUFFOCATING);
            accessor.apocbf$setIsViewBlocking(DEFAULT_SUFFOCATING);
        }
    }

    /**
     * 按方块实例查询补齐的地图色（优先按全限定类名命中，再用注册名兜底）。
     */
    @Nullable
    public static MapColor getMapColorForBlock(@Nullable Object blockObj) {
        if (blockObj == null) {
            return null;
        }
        String className = blockObj.getClass().getName();
        if (className.startsWith(APOC_BLOCK_PACKAGE_PREFIX)) {
            MapColor byClass = CLASS_MAP_COLORS.get(className);
            if (byClass != null) {
                return byClass;
            }
        }
        if (blockObj instanceof Block block) {
            ResourceLocation key = ForgeRegistries.BLOCKS.getKey(block);
            if (key != null && "apocalypsenow".equals(key.getNamespace())) {
                return PATH_MAP_COLORS.get(key.getPath());
            }
        }
        return null;
    }

    /**
     * 计算与原版方块基类一致的光照衰减值，用于修复沙袋半砖与楼梯硬编码零遮光的问题。
     */
    public static int computeVanillaLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.isSolidRender(level, pos)) {
            return level.getMaxLightLevel();
        }
        return state.propagatesSkylightDown(level, pos) ? 0 : 1;
    }

    /**
     * 校验目标实体是否为可触发地雷、捕兽夹或树叶陷阱的有效生物（过滤掉落物、经验球、盔甲架、创造与旁观者）。
     */
    public static boolean isValidTrapTriggerEntity(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return false;
        }
        if (living instanceof ArmorStand) {
            return false;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        return true;
    }

    /**
     * 校验目标实体是否为可受刺类、铁丝网、电网或辐射伤害的有效生物（保护掉落物、经验球、船、矿车、盔甲架及创造/旁观者）。
     */
    public static boolean isValidHazardLivingTarget(@Nullable Entity entity) {
        return isValidTrapTriggerEntity(entity);
    }

    /**
     * 在同一服务端游戏刻内对同类危险方块伤害去重，消除实体内部与踩踏双回调同刻重复扣血。
     */
    public static boolean markHazardTickOnce(ServerLevel level, Entity entity, int hazardGroup) {
        ensureStopHookRegistered();
        WeakHashMap<Entity, Long> map = switch (hazardGroup) {
            case HAZARD_ELECTRIC -> LAST_ELECTRIC_TICK;
            case HAZARD_BEARTRAP -> LAST_BEARTRAP_TICK;
            default -> LAST_SPIKE_TICK;
        };
        long gameTime = level.getGameTime();
        Long lastTick = map.get(entity);
        if (lastTick != null && lastTick == gameTime) {
            return false;
        }
        map.put(entity, gameTime);
        return true;
    }

    /**
     * 纸垃圾支撑检查（事件驱动，彻底替代每刻空转自调度）：下方为空气或无碰撞支撑方块时在服务端销毁并掉落纸垃圾。
     */
    public static void checkPaperTrashSupport(LevelAccessor world, BlockPos pos, BlockState currentState) {
        if (world == null || world.isClientSide() || currentState.isAir()) {
            return;
        }
        BlockPos belowPos = pos.below();
        BlockState belowState = world.getBlockState(belowPos);
        boolean unsupported = belowState.isAir()
                || (!belowState.blocksMotion() && belowState.getCollisionShape(world, belowPos).isEmpty());
        if (!unsupported) {
            return;
        }
        world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        world.levelEvent(2001, pos, Block.getId(ApocalypsenowModBlocks.PAPERTRASH.get().defaultBlockState()));
        if (world instanceof ServerLevel serverLevel) {
            ItemEntity drop = new ItemEntity(
                    serverLevel,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.25D,
                    pos.getZ() + 0.5D,
                    new ItemStack(ApocalypsenowModBlocks.PAPERTRASH.get())
            );
            drop.setPickUpDelay(10);
            serverLevel.addFreshEntity(drop);
        }
    }

    /**
     * 检测煤气罐或炸药桶上方是否着火；着火时登记单次 60 刻防重入引信并调度一次计划刻，无火时立即清除倒计时。
     */
    public static void checkExplosiveCanisterFire(ServerLevel level, BlockPos pos, Block block) {
        ensureStopHookRegistered();
        BlockPos immutablePos = pos.immutable();
        ResourceKey<Level> dim = level.dimension();
        if (!level.getBlockState(immutablePos.above()).is(Blocks.FIRE)) {
            clearExplosiveFuse(dim, immutablePos);
            return;
        }
        Map<BlockPos, Long> dimMap = EXPLOSIVE_FUSE_DEADLINES.computeIfAbsent(dim, k -> new HashMap<>());
        if (dimMap.containsKey(immutablePos)) {
            return;
        }
        long deadline = level.getGameTime() + 60L;
        dimMap.put(immutablePos, deadline);
        if (!level.getBlockTicks().hasScheduledTick(immutablePos, block)) {
            level.scheduleTick(immutablePos, block, 60);
        }
    }

    /**
     * 处理煤气罐与炸药桶的计划刻引爆逻辑：防重入、防 60 刻内连续叠炸，同时自动终止旧存档残留空转。
     */
    public static void handleExplosiveFireTick(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        ensureStopHookRegistered();
        BlockPos pos = BlockPos.containing(x, y, z).immutable();
        ResourceKey<Level> dim = level.dimension();
        BlockState currentState = level.getBlockState(pos);
        Block block = currentState.getBlock();
        if (currentState.isAir() || !level.getBlockState(pos.above()).is(Blocks.FIRE)) {
            clearExplosiveFuse(dim, pos);
            return;
        }
        Map<BlockPos, Long> dimMap = EXPLOSIVE_FUSE_DEADLINES.computeIfAbsent(dim, k -> new HashMap<>());
        Long deadline = dimMap.get(pos);
        long now = level.getGameTime();
        if (deadline == null) {
            // 首次检测到上方着火（含旧存档残留计划刻），启动单次 60 刻引信
            dimMap.put(pos, now + 60L);
            if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
                level.scheduleTick(pos, block, 60);
            }
            return;
        }
        if (now < deadline) {
            int remaining = (int) Math.max(1L, deadline - now);
            if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
                level.scheduleTick(pos, block, remaining);
            }
            return;
        }
        // 引信到期：先清理记录并移除自身方块防止自身爆炸回调再次叠炸，再执行单次爆炸
        clearExplosiveFuse(dim, pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4.0F, Level.ExplosionInteraction.TNT);
        if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
        }
    }

    private static void clearExplosiveFuse(ResourceKey<Level> dim, BlockPos pos) {
        Map<BlockPos, Long> dimMap = EXPLOSIVE_FUSE_DEADLINES.get(dim);
        if (dimMap != null) {
            dimMap.remove(pos);
            if (dimMap.isEmpty()) {
                EXPLOSIVE_FUSE_DEADLINES.remove(dim);
            }
        }
    }

    /**
     * 在客户端本地为空投箱生成信号烟雾粒子（零服务端发包、零服务端刻调度，遵守原模组配置开关）。
     */
    public static void spawnDropboxSmokeClient(Level level, BlockPos pos, RandomSource random) {
        if (level == null || !level.isClientSide() || !ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (!isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.DROP_BOX_SMOKE, true)) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            double px = pos.getX() + 0.5D + random.nextGaussian() * 0.5D;
            double py = pos.getY() + 3.0D + random.nextGaussian() * 1.5D;
            double pz = pos.getZ() + 0.5D + random.nextGaussian() * 0.5D;
            level.addParticle(ApocalypsenowModParticleTypes.DROPBOXSMOKE.get(), px, py, pz, 0.0D, 0.0D, 0.0D);
        }
    }

    /**
     * 核废料桶辐射范围检测优化：仅扫描存活生物并直接遍历（去除全实体流与距离排序分配，跳过创造与旁观者）。
     */
    public static void applyToxicWasteRadiation(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        if (!isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                || !isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.RADIATION_EFFECT, true)) {
            return;
        }
        double cx = x + 0.5D;
        double cy = y + 0.5D;
        double cz = z + 0.5D;
        AABB box = new AABB(cx - 3.0D, cy - 3.0D, cz - 3.0D, cx + 3.0D, cy + 3.0D, cz + 3.0D);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box, ApocBlockHelper::isValidHazardLivingTarget);
        if (targets.isEmpty()) {
            return;
        }
        MobEffect radiation = ApocalypsenowModMobEffects.RADIATIONSICKNESS.get();
        for (LivingEntity target : targets) {
            // 扫描周期已节流为 20 刻，持续时间设为 30 刻以维持连续辐射体验不断档
            target.addEffect(new MobEffectInstance(radiation, 30, 1, false, false));
        }
    }

    /**
     * 雨水收集器即时雨天收集判定（取消原版 1500 刻套 1600 刻全局延迟队列重叠堆积）。
     */
    public static void tryFillRainCollectorImmediate(LevelAccessor world, BlockPos pos) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        if (!level.getBlockState(pos).is(ApocalypsenowModBlocks.RAIN_COLLECTOR.get())) {
            return;
        }
        if (level.isRaining() && level.canSeeSkyFromBelowWater(pos) && level.getRandom().nextFloat() < 0.2F) {
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
            level.setBlock(pos, ApocalypsenowModBlocks.RAIN_COLLECTOR_FULL.get().defaultBlockState(), 3);
        }
    }

    /**
     * 满水雨水收集器右键取水修复：仅服务端执行、直接扣主手空桶（创造不扣）、即时给水桶且取消冗余空气替换。
     */
    public static void handleRainCollectorFullClick(LevelAccessor world, double x, double y, double z, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel level) || !(entity instanceof Player player)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.getBlockState(pos).is(ApocalypsenowModBlocks.RAIN_COLLECTOR_FULL.get())) {
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.is(Items.BUCKET)) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            mainHand.shrink(1);
        }
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.WATER_BUCKET));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.setBlock(pos, ApocalypsenowModBlocks.RAIN_COLLECTOR.get().defaultBlockState(), 3);
    }

    /**
     * 17 种油桶右键打水/倒水修复：仅服务端执行、采用精确方块坐标、使用有效储罐索引 0、创造模式不扣桶。
     */
    public static void handleBarrelWaterClick(LevelAccessor world, double x, double y, double z, @Nullable Player player) {
        if (!(world instanceof ServerLevel level) || player == null) {
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.is(Items.BUCKET) && !mainHand.is(Items.WATER_BUCKET)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) {
            return;
        }
        blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, null).ifPresent(handler -> {
            if (handler.getTanks() <= 0) {
                return;
            }
            if (mainHand.is(Items.BUCKET)) {
                FluidStack stored = handler.getFluidInTank(0);
                if (stored.getAmount() < 1000) {
                    return;
                }
                FluidStack simulated = handler.drain(1000, IFluidHandler.FluidAction.SIMULATE);
                if (simulated.getAmount() < 1000) {
                    return;
                }
                FluidStack drained = handler.drain(1000, IFluidHandler.FluidAction.EXECUTE);
                if (drained.getAmount() >= 1000) {
                    if (!player.getAbilities().instabuild) {
                        mainHand.shrink(1);
                    }
                    ItemStack waterBucket = new ItemStack(Items.WATER_BUCKET);
                    if (!player.getInventory().add(waterBucket)) {
                        player.drop(waterBucket, false);
                    }
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }
            } else if (mainHand.is(Items.WATER_BUCKET)) {
                FluidStack water = new FluidStack(Fluids.WATER, 1000);
                int simulatedFill = handler.fill(water, IFluidHandler.FluidAction.SIMULATE);
                if (simulatedFill < 1000) {
                    return;
                }
                int filled = handler.fill(water, IFluidHandler.FluidAction.EXECUTE);
                if (filled >= 1000) {
                    if (!player.getAbilities().instabuild) {
                        mainHand.shrink(1);
                        ItemStack emptyBucket = new ItemStack(Items.BUCKET);
                        if (!player.getInventory().add(emptyBucket)) {
                            player.drop(emptyBucket, false);
                        }
                    }
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }
            }
        });
    }

    /**
     * 绳索起点放置后的服务端安全向下延伸（消除客户端幽灵方块、双重音效与建筑下限越界）。
     */
    public static void handleRopeAdded(LevelAccessor world, double x, double y, double z, boolean isClimbingRope) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockPos below = pos.below();
        if (below.getY() < level.getMinBuildHeight()) {
            return;
        }
        if (level.getBlockState(below).isAir()) {
            Block extension = isClimbingRope
                    ? ApocalypsenowModBlocks.CLIMBINGROPEEXTENSION.get()
                    : ApocalypsenowModBlocks.ROPEEXTENSION.get();
            level.setBlock(below, extension.defaultBlockState(), 3);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    /**
     * 绳索延伸块放置时按需调度一次计划刻（仅上方悬空或下方可继续延伸时调度，触底后零空转）。
     */
    public static void scheduleRopeExtensionIfNeeded(ServerLevel level, BlockPos pos, Block block, int delay) {
        boolean topAir = level.getBlockState(pos.above()).isAir();
        BlockPos below = pos.below();
        boolean canExtend = below.getY() >= level.getMinBuildHeight() && level.getBlockState(below).isAir();
        if (topAir || canExtend) {
            if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
                level.scheduleTick(pos, block, topAir ? 2 : delay);
            }
        }
    }

    /**
     * 绳索延伸块计划刻执行逻辑：上方断开则自毁，下方有空则延伸一格并停止自身循环。
     */
    public static void handleRopeExtensionTick(LevelAccessor world, double x, double y, double z, boolean isClimbingRope) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        Block expectedBlock = isClimbingRope
                ? ApocalypsenowModBlocks.CLIMBINGROPEEXTENSION.get()
                : ApocalypsenowModBlocks.ROPEEXTENSION.get();
        if (!level.getBlockState(pos).is(expectedBlock)) {
            return;
        }
        if (level.getBlockState(pos.above()).isAir()) {
            level.destroyBlock(pos, false);
            return;
        }
        BlockPos below = pos.below();
        if (below.getY() >= level.getMinBuildHeight() && level.getBlockState(below).isAir()) {
            level.setBlock(below, expectedBlock.defaultBlockState(), 3);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    /**
     * 绳索延伸块邻居更新驱动：上方断开立即级联拆除，下方挖空自动继续垂落。
     */
    public static void onRopeExtensionNeighborChanged(ServerLevel level, BlockPos pos, Block block) {
        boolean topAir = level.getBlockState(pos.above()).isAir();
        if (topAir) {
            if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
                level.scheduleTick(pos, block, 2);
            }
            return;
        }
        BlockPos below = pos.below();
        if (below.getY() >= level.getMinBuildHeight() && level.getBlockState(below).isAir()) {
            int delay = block == ApocalypsenowModBlocks.CLIMBINGROPEEXTENSION.get() ? 8 : 10;
            if (!level.getBlockTicks().hasScheduledTick(pos, block)) {
                level.scheduleTick(pos, block, delay);
            }
        }
    }

    /**
     * 捕兽夹闭合触发（仅服务端执行，单次方块替换并播放一次闭合音效）。
     */
    public static void triggerBeartrap(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.getBlockState(pos).is(ApocalypsenowModBlocks.BEAR_TRAP.get())) {
            return;
        }
        level.setBlock(pos, ApocalypsenowModBlocks.BEARTRAPACTIVATED.get().defaultBlockState(), 3);
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(BEARTRAP_SOUND_ID);
        if (sound != null) {
            level.playSound(null, pos, sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    /**
     * 已重置捕兽夹右键上膛（仅服务端单次替换方块）。
     */
    public static void rearmBeartrap(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.getBlockState(pos).is(ApocalypsenowModBlocks.BEARTRAPNEUTRAL.get())) {
            return;
        }
        level.setBlock(pos, ApocalypsenowModBlocks.BEAR_TRAP.get().defaultBlockState(), 3);
    }

    /**
     * 已触发捕兽夹夹伤与 200 刻自动复位：过滤非有效生物、同刻去重、改用原生计划刻单次去重彻底消除全局延迟队列灌爆。
     */
    public static void handleBeartrapActivatedHazard(LevelAccessor world, double x, double y, double z, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel level) || !isValidHazardLivingTarget(entity)) {
            return;
        }
        if (!markHazardTickOnce(level, entity, HAZARD_BEARTRAP)) {
            return;
        }
        LivingEntity living = (LivingEntity) entity;
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 244, false, false));
        living.hurt(createGenericDamage(level), 0.5F);
        if (isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true)) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BLEEDING.get(), 240, 1, false, false));
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        Block activatedBlock = ApocalypsenowModBlocks.BEARTRAPACTIVATED.get();
        if (level.getBlockState(pos).is(activatedBlock) && !level.getBlockTicks().hasScheduledTick(pos, activatedBlock)) {
            level.scheduleTick(pos, activatedBlock, 200);
        }
    }

    /**
     * 铁丝网与木刺类（14 种方块共用）服务端安全结算：过滤非有效生物并同刻去重。
     */
    public static void handleBarbedWireHazard(LevelAccessor world, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel level) || !isValidHazardLivingTarget(entity)) {
            return;
        }
        if (!markHazardTickOnce(level, entity, HAZARD_SPIKE)) {
            return;
        }
        LivingEntity living = (LivingEntity) entity;
        if (isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1, 1, false, false));
            if (!living.hasEffect(ApocalypsenowModMobEffects.PROTECTEDSKIN.get())
                    && isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true)) {
                living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BLEEDING.get(), 300, 1, false, false));
            }
        }
        living.hurt(createGenericDamage(level), 2.0F);
    }

    /**
     * 地面尖刺与玻璃尖刺（2 种方块共用）服务端安全结算：过滤非有效生物并同刻去重。
     */
    public static void handleGroundSpikesHazard(LevelAccessor world, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel level) || !isValidHazardLivingTarget(entity)) {
            return;
        }
        if (!markHazardTickOnce(level, entity, HAZARD_SPIKE)) {
            return;
        }
        LivingEntity living = (LivingEntity) entity;
        if (isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)) {
            if (living.hasEffect(ApocalypsenowModMobEffects.PROTECTEDFOOT.get())) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false));
            } else if (isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true)) {
                living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BLEEDING.get(), 300, 1, false, false));
            }
        }
        living.hurt(createGenericDamage(level), 2.0F);
    }

    /**
     * 铁丝围栏（1 种方块）服务端安全结算：过滤非有效生物并同刻去重。
     */
    public static void handleWireFenceHazard(LevelAccessor world, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel level) || !isValidHazardLivingTarget(entity)) {
            return;
        }
        if (!markHazardTickOnce(level, entity, HAZARD_SPIKE)) {
            return;
        }
        LivingEntity living = (LivingEntity) entity;
        if (isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)) {
            boolean protectedPlayer = living instanceof Player && living.hasEffect(ApocalypsenowModMobEffects.PROTECTEDSKIN.get());
            if (!protectedPlayer && isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true)) {
                living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BLEEDING.get(), 120, 1, false, false));
            }
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false));
        }
        living.hurt(createGenericDamage(level), 1.0F);
    }

    /**
     * 电网与警示电网（2 种方块共用）服务端安全结算：保护掉落物、经验球、盔甲架与创造/旁观者，并同刻去重。
     */
    public static void handleElectricFenceHazard(LevelAccessor world, @Nullable Entity entity) {
        if (!(world instanceof ServerLevel level) || !isValidHazardLivingTarget(entity)) {
            return;
        }
        if (!markHazardTickOnce(level, entity, HAZARD_ELECTRIC)) {
            return;
        }
        LivingEntity living = (LivingEntity) entity;
        if (isApocConfigEnabled(ApocalypsenowconfigurationConfiguration.ELETRICAL_DAMAGE, true)) {
            MobEffect electric = ApocalypsenowModMobEffects.ELETRICALDAMAGE.get();
            MobEffectInstance existing = living.getEffect(electric);
            if (existing == null || existing.getDuration() <= 40 || existing.getAmplifier() < 1) {
                living.addEffect(new MobEffectInstance(electric, 60, 1, false, false));
            }
        } else {
            living.hurt(createGenericDamage(level), 1.0F);
        }
    }

    private static DamageSource createGenericDamage(LevelAccessor world) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC));
    }

    private static boolean isApocConfigEnabled(net.minecraftforge.common.ForgeConfigSpec.ConfigValue<Boolean> value, boolean fallback) {
        if (!ApocalypsenowconfigurationConfiguration.SPEC.isLoaded()) {
            return fallback;
        }
        Boolean result = value.get();
        return result != null ? result : fallback;
    }
}
