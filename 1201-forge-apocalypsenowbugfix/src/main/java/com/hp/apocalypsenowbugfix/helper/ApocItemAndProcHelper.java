package com.hp.apocalypsenowbugfix.helper;

import com.hp.apocalypsenowbugfix.ApocalypseNowBugFixMod;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.configuration.ApocalypsenowconfigurationConfiguration;
import net.mcreator.apocalypsenow.init.ApocalypsenowModBlocks;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.init.ApocalypsenowModParticleTypes;
import net.mcreator.apocalypsenow.init.ApocalypsenowModSounds;
import net.mcreator.apocalypsenow.item.NeedleItem;
import net.mcreator.apocalypsenow.item.SoapItem;
import net.mcreator.apocalypsenow.item.SyringeItem;
import net.mcreator.apocalypsenow.item.TowelItem;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 药水效果、医疗链、家具扳手、工具物品、进度安全与文本本地化的统一辅助实现（遵循 MCR-44，静态状态全部集中于此）。
 */
@Mod.EventBusSubscriber(modid = ApocalypseNowBugFixMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ApocItemAndProcHelper {

    /** 击杀原版怪物进度标识，用于避免缺失进度时发生空指针崩溃。 */
    public static final ResourceLocation ADV_KILL_A_MOB = new ResourceLocation("minecraft", "adventure/kill_a_mob");

    /** 技能书对应的进度标识常量。 */
    public static final ResourceLocation ADV_FORGING_IN_MORIA = new ResourceLocation("apocalypsenow", "forgingin_moria");
    public static final ResourceLocation ADV_BOB_THE_CONSTRUCTOR = new ResourceLocation("apocalypsenow", "bobtheconstructor");
    public static final ResourceLocation ADV_PROPERTY_BROTHERS = new ResourceLocation("apocalypsenow", "property_brothers");
    public static final ResourceLocation ADV_ELECTRICAL_ENGINEERING = new ResourceLocation("apocalypsenow", "electricalengineeringiseasy");
    public static final ResourceLocation ADV_FIRSTWORLD_DOCTOR = new ResourceLocation("apocalypsenow", "firstworld_doctor");
    public static final ResourceLocation ADV_THE_CHEF = new ResourceLocation("apocalypsenow", "thechef");

    /** 电锯可锯断方块标签，修正原过程错误使用的 mod 命名空间。 */
    private static final TagKey<Block> CHAINSAW_BLOCKS_TAG = BlockTags.create(new ResourceLocation("apocalypsenow", "chainsaw"));

    /** 冰面方块标签缓存，避免滑冰靴每刻重复构造标签对象。 */
    private static final TagKey<Block> ICE_BLOCKS_TAG = BlockTags.create(new ResourceLocation("minecraft", "ice"));

    /** 水壶灌水失败随机提示原文表。 */
    private static final String[] CANTEEN_NO_WATER_LITERALS = new String[]{
            "Not enought Water...",
            "There is no water here...",
            "Maybe somewhere else...",
            "Maybe this isn't appropriate for that...",
            "Dry like a desert..."
    };

    /** 水壶满饱食度随机提示原文表。 */
    private static final String[] CANTEEN_FULL_LITERALS = new String[]{
            "I am full...",
            "I don't need to drink anymore...",
            "My hunger is satisfied...",
            "I'm not thirsty..."
    };

    /** 当前服务端刻末尾立即执行的任务队列，用于隔离药水遍历期间的 Map 修改（根治 MCR-55）。 */
    private static final ConcurrentLinkedQueue<Runnable> END_OF_TICK_QUEUE = new ConcurrentLinkedQueue<>();

    /** 新提交的延时任务入队缓冲，避免多线程或回调内修改主任务表。 */
    private static final ConcurrentLinkedQueue<DelayedTask> INCOMING_DELAYED_TASKS = new ConcurrentLinkedQueue<>();

    /** 仅在服务端主线程遍历的延时任务表，避免 O(N*M) 移除与队列泄漏。 */
    private static final List<DelayedTask> ACTIVE_DELAYED_TASKS = new ArrayList<>();

    /** 激活态捕兽夹延时复位去重表，保证同一坐标最多存在一个 200 刻复位任务。 */
    private static final Set<BeartrapKey> PENDING_BEARTRAP_RESETS = ConcurrentHashMap.newKeySet();

    /** 96 个物品硬编码英文提示到标准翻译键的精确映射表（共 54 条去重文本）。 */
    private static final Map<String, String> TOOLTIP_LITERAL_TO_KEY = new HashMap<>();

    /** 过程动作栏硬编码英文到标准翻译键的精确映射表（共 23 条）。 */
    private static final Map<String, String> MESSAGE_LITERAL_TO_KEY = new HashMap<>();

    static {
        ApocalypseNowBugFixMod.registerServerStopHook(ApocItemAndProcHelper::clearAllPendingTasks);
        initLocalizationMaps();
    }

    private ApocItemAndProcHelper() {
    }

    private record BeartrapKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private static final class DelayedTask {
        int ticksRemaining;
        final Runnable action;

        DelayedTask(int ticksRemaining, Runnable action) {
            this.ticksRemaining = Math.max(1, ticksRemaining);
            this.action = action;
        }
    }

    private static void initLocalizationMaps() {
        TOOLTIP_LITERAL_TO_KEY.put("§4§n[+ Bleeding Effect]", "tooltip.apocalypsenow.bleeding_effect");
        TOOLTIP_LITERAL_TO_KEY.put("§4§n[++ Bleeding Effect]", "tooltip.apocalypsenow.severe_bleeding_effect");
        TOOLTIP_LITERAL_TO_KEY.put("§2[Immune to Poison Effect]", "tooltip.apocalypsenow.immune_poison");
        TOOLTIP_LITERAL_TO_KEY.put("§2[Immune to Posion Effect]", "tooltip.apocalypsenow.immune_poison_typo");
        TOOLTIP_LITERAL_TO_KEY.put("§9§n[+ Electrical Damage Effect]", "tooltip.apocalypsenow.electrical_damage_effect");
        TOOLTIP_LITERAL_TO_KEY.put("§2[Read for XP]", "tooltip.apocalypsenow.read_for_xp");
        TOOLTIP_LITERAL_TO_KEY.put("§e§n[+ Flame Module]", "tooltip.apocalypsenow.flame_module");
        TOOLTIP_LITERAL_TO_KEY.put("§7§n[+ Reinforced]", "tooltip.apocalypsenow.reinforced");
        TOOLTIP_LITERAL_TO_KEY.put("§7§n[Face Adaptation]", "tooltip.apocalypsenow.face_adaptation");
        TOOLTIP_LITERAL_TO_KEY.put("§2Click on the military communications radio to get the air drop command", "tooltip.apocalypsenow.radio_airdrop_hint");
        TOOLTIP_LITERAL_TO_KEY.put("§2Shift-Right click on any trash can to clean it", "tooltip.apocalypsenow.trash_clean_hint");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use it to get rid of infections]", "tooltip.apocalypsenow.cure_infection");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to get rid of infections]", "tooltip.apocalypsenow.cure_infection_saline");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to recover health]", "tooltip.apocalypsenow.recover_health");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use with a syringe]", "tooltip.apocalypsenow.use_with_syringe");
        TOOLTIP_LITERAL_TO_KEY.put("§nPress N to turn on/off night vision", "tooltip.apocalypsenow.night_vision_toggle");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture Brazilian military clothing)", "tooltip.apocalypsenow.tag_brazilian");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture British military clothing)", "tooltip.apocalypsenow.tag_british");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture Canada military clothing)", "tooltip.apocalypsenow.tag_canada");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture China military clothing)", "tooltip.apocalypsenow.tag_china");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture Italian military clothing)", "tooltip.apocalypsenow.tag_italian");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture Japan military clothing)", "tooltip.apocalypsenow.tag_japan");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture Mexican military clothing)", "tooltip.apocalypsenow.tag_mexican");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture RUSSIAN military clothing)", "tooltip.apocalypsenow.tag_russian");
        TOOLTIP_LITERAL_TO_KEY.put("(Used to manufacture USA military clothing)", "tooltip.apocalypsenow.tag_usa");
        TOOLTIP_LITERAL_TO_KEY.put("CREATIVE ITEM ONLY", "tooltip.apocalypsenow.creative_only");
        TOOLTIP_LITERAL_TO_KEY.put("Click to switch between variations of Apocalypse Now block textures that contain more them 2 textures", "tooltip.apocalypsenow.furniture_wrench_hint");
        TOOLTIP_LITERAL_TO_KEY.put("Quack", "tooltip.apocalypsenow.rubber_duck_quack");
        TOOLTIP_LITERAL_TO_KEY.put("Right-click to open", "tooltip.apocalypsenow.right_click_open");
        TOOLTIP_LITERAL_TO_KEY.put("Used in the manufacture of hydrochloric acid", "tooltip.apocalypsenow.mfg_hydrochloric_acid");
        TOOLTIP_LITERAL_TO_KEY.put("used in the manufacture of purification pills", "tooltip.apocalypsenow.mfg_purification_pills");
        TOOLTIP_LITERAL_TO_KEY.put("used in the manufacture of synthetic adrenaline", "tooltip.apocalypsenow.mfg_synthetic_adrenaline");
        TOOLTIP_LITERAL_TO_KEY.put("§2[Holds an unopened can in left hand and right-click to open it]", "tooltip.apocalypsenow.can_opener_hint");
        TOOLTIP_LITERAL_TO_KEY.put("§5High Quality Cigarettes", "tooltip.apocalypsenow.high_quality_cigarettes");
        TOOLTIP_LITERAL_TO_KEY.put("§5High Quality Cigarret", "tooltip.apocalypsenow.high_quality_cigarette");
        TOOLTIP_LITERAL_TO_KEY.put("§7§n[Ammo For Nail Gun]", "tooltip.apocalypsenow.ammo_nail_gun");
        TOOLTIP_LITERAL_TO_KEY.put("§8Low Quality Cigarret", "tooltip.apocalypsenow.low_quality_cigarette");
        TOOLTIP_LITERAL_TO_KEY.put("§9§n[+ Speed In Ice]", "tooltip.apocalypsenow.speed_in_ice");
        TOOLTIP_LITERAL_TO_KEY.put("§aMedium Quality Cigarette", "tooltip.apocalypsenow.medium_quality_cigarette");
        TOOLTIP_LITERAL_TO_KEY.put("§aMedium Quality Cigarettes", "tooltip.apocalypsenow.medium_quality_cigarettes");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Put together with adranaline or morphine/Or right click to take you blood out]", "tooltip.apocalypsenow.syringe_hint");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use in case of major damage]", "tooltip.apocalypsenow.suture_kit_hint");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use it to stop bleedings]", "tooltip.apocalypsenow.stop_bleedings_bandage");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use it to stop severe bleedings]", "tooltip.apocalypsenow.stop_severe_bleeding");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use it to take your blood out]", "tooltip.apocalypsenow.empty_blood_bag_hint");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to fix a broken leg]", "tooltip.apocalypsenow.fix_broken_leg");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to get an adrenaline boost]", "tooltip.apocalypsenow.adrenaline_boost");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to heal yourself]", "tooltip.apocalypsenow.morphine_heal");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to make the pain go away]", "tooltip.apocalypsenow.relieve_pain");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to stop it bleeding]", "tooltip.apocalypsenow.stop_bleeding_clean_rags");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use to stop it bleedings]", "tooltip.apocalypsenow.stop_bleeding_rags");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Use with contaminated water]", "tooltip.apocalypsenow.use_with_contaminated_water");
        TOOLTIP_LITERAL_TO_KEY.put("§c[Used To fill up empty blood bags]", "tooltip.apocalypsenow.fill_empty_blood_bags");
        TOOLTIP_LITERAL_TO_KEY.put("§f§oUsed for most crafting the melee weapons", "tooltip.apocalypsenow.handle_grip_hint");

        MESSAGE_LITERAL_TO_KEY.put("my wound got worse...", "message.apocalypsenow.wound_worse");
        MESSAGE_LITERAL_TO_KEY.put("I got scratched", "message.apocalypsenow.got_scratched");
        MESSAGE_LITERAL_TO_KEY.put("I'm turning into one of them...", "message.apocalypsenow.turning_zombie");
        MESSAGE_LITERAL_TO_KEY.put("I Lost some blood...", "message.apocalypsenow.pos_bleeding");
        MESSAGE_LITERAL_TO_KEY.put("My leg is better...", "message.apocalypsenow.pos_broken_leg");
        MESSAGE_LITERAL_TO_KEY.put("The antibiotics are working...", "message.apocalypsenow.pos_infection");
        MESSAGE_LITERAL_TO_KEY.put("The pain is going away...", "message.apocalypsenow.pos_pain");
        MESSAGE_LITERAL_TO_KEY.put("that should fix the scratch...", "message.apocalypsenow.pos_scratch");
        MESSAGE_LITERAL_TO_KEY.put("I Lost a lot of blood...", "message.apocalypsenow.pos_severe_bleeding");
        MESSAGE_LITERAL_TO_KEY.put("North", "message.apocalypsenow.compass.north");
        MESSAGE_LITERAL_TO_KEY.put("South", "message.apocalypsenow.compass.south");
        MESSAGE_LITERAL_TO_KEY.put("West", "message.apocalypsenow.compass.west");
        MESSAGE_LITERAL_TO_KEY.put("East", "message.apocalypsenow.compass.east");
        MESSAGE_LITERAL_TO_KEY.put("Not enought Water...", "message.apocalypsenow.canteen.not_enough_water");
        MESSAGE_LITERAL_TO_KEY.put("There is no water here...", "message.apocalypsenow.canteen.no_water_here");
        MESSAGE_LITERAL_TO_KEY.put("Maybe somewhere else...", "message.apocalypsenow.canteen.maybe_somewhere_else");
        MESSAGE_LITERAL_TO_KEY.put("Maybe this isn't appropriate for that...", "message.apocalypsenow.canteen.not_appropriate");
        MESSAGE_LITERAL_TO_KEY.put("Dry like a desert...", "message.apocalypsenow.canteen.dry_desert");
        MESSAGE_LITERAL_TO_KEY.put("I am full...", "message.apocalypsenow.canteen.full");
        MESSAGE_LITERAL_TO_KEY.put("I don't need to drink anymore...", "message.apocalypsenow.canteen.no_need_drink");
        MESSAGE_LITERAL_TO_KEY.put("My hunger is satisfied...", "message.apocalypsenow.canteen.hunger_satisfied");
        MESSAGE_LITERAL_TO_KEY.put("I'm not thirsty...", "message.apocalypsenow.canteen.not_thirsty");
        MESSAGE_LITERAL_TO_KEY.put("This is Empty...", "message.apocalypsenow.canteen.empty");
    }

    // ==================== 服务端延迟队列与生命周期事件 ====================

    /**
     * 清空本辅助类持有的全部延迟队列与去重表，防止停服切档残留旧世界引用。
     */
    public static void clearAllPendingTasks() {
        END_OF_TICK_QUEUE.clear();
        INCOMING_DELAYED_TASKS.clear();
        ACTIVE_DELAYED_TASKS.clear();
        PENDING_BEARTRAP_RESETS.clear();
    }

    /**
     * 登记在当前服务端刻结束阶段执行的任务（安全修改药水列表，避免遍历期间并发修改异常）。
     */
    public static void enqueueEndOfTick(Runnable task) {
        if (task != null) {
            END_OF_TICK_QUEUE.add(task);
        }
    }

    /**
     * 登记延时指定服务端刻后执行的任务。
     */
    public static void enqueueDelayed(int delayTicks, Runnable task) {
        if (task == null) {
            return;
        }
        if (delayTicks <= 0) {
            END_OF_TICK_QUEUE.add(task);
            return;
        }
        INCOMING_DELAYED_TASKS.add(new DelayedTask(delayTicks, task));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        // 先执行本刻末尾立即任务（限制单次轮询上限防止极端循环提交）
        int guard = 0;
        Runnable immediate;
        while (guard++ < 4096 && (immediate = END_OF_TICK_QUEUE.poll()) != null) {
            try {
                immediate.run();
            } catch (Throwable t) {
                ApocalypseNowBugFixMod.LOGGER.error("Error running end-of-tick medical/effect task", t);
            }
        }

        // 将新提交的延时任务并入主列表
        DelayedTask incoming;
        while ((incoming = INCOMING_DELAYED_TASKS.poll()) != null) {
            ACTIVE_DELAYED_TASKS.add(incoming);
        }

        if (ACTIVE_DELAYED_TASKS.isEmpty()) {
            return;
        }

        Iterator<DelayedTask> iterator = ACTIVE_DELAYED_TASKS.iterator();
        while (iterator.hasNext()) {
            DelayedTask task = iterator.next();
            task.ticksRemaining--;
            if (task.ticksRemaining <= 0) {
                iterator.remove();
                try {
                    task.action.run();
                } catch (Throwable t) {
                    ApocalypseNowBugFixMod.LOGGER.error("Error running delayed medical/procedure task", t);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        clearAllPendingTasks();
    }

    /**
     * 监听药水自然倒计时归零事件，统一替代原模组脆弱的 removeAttributeModifiers 到期回调（根治 MCR-25 与 MCR-55）。
     */
    @SubscribeEvent
    public static void onMobEffectExpired(MobEffectEvent.Expired event) {
        if (event == null || event.isCanceled() || !ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        MobEffectInstance instance = event.getEffectInstance();
        if (entity == null || instance == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        MobEffect effect = instance.getEffect();

        if (effect == ApocalypsenowModMobEffects.SCRATCH.get()) {
            boolean infectionAllowed = isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                    && isModConfigTrue(ApocalypsenowconfigurationConfiguration.INFECTION_EFFECT, true);
            enqueueEndOfTick(() -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide()) {
                    return;
                }
                if (infectionAllowed && !hasBandageProtection(entity)) {
                    entity.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.INFECTION.get(), 54000, 1, false, false));
                }
            });
            enqueueDelayed(40, () -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide()) {
                    return;
                }
                if (!hasBandageProtection(entity)) {
                    entity.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.POSSCRATCH.get(), 180, 1, false, false));
                }
            });
        } else if (effect == ApocalypsenowModMobEffects.ZOMBIFICATION.get()) {
            boolean zombificationAllowed = isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                    && isModConfigTrue(ApocalypsenowconfigurationConfiguration.ZOMBIFICATION_EFFECT, true);
            if (!zombificationAllowed || isCreativeOrSpectator(entity)) {
                return;
            }
            enqueueEndOfTick(() -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide() || isCreativeOrSpectator(entity)) {
                    return;
                }
                if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                        || !isModConfigTrue(ApocalypsenowconfigurationConfiguration.ZOMBIFICATION_EFFECT, true)) {
                    return;
                }
                entity.hurt(entity.level().damageSources().generic(), 100.0F);
            });
        } else if (effect == ApocalypsenowModMobEffects.BITE.get()) {
            if (isCreativeOrSpectator(entity)) {
                return;
            }
            enqueueDelayed(24000, () -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide() || isCreativeOrSpectator(entity)) {
                    return;
                }
                if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                        || !isModConfigTrue(ApocalypsenowconfigurationConfiguration.ZOMBIFICATION_EFFECT, true)) {
                    return;
                }
                entity.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ZOMBIFICATION.get(), 9999, 1, false, false));
            });
        } else if (effect == ApocalypsenowModMobEffects.BROKENLEG.get()) {
            enqueueDelayed(20, () -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide()) {
                    return;
                }
                if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                        || !isModConfigTrue(ApocalypsenowconfigurationConfiguration.BROKEN_LEG, true)) {
                    return;
                }
                if (!entity.hasEffect(ApocalypsenowModMobEffects.SPLINTEDLEG.get())) {
                    entity.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.POSBROKENLEG.get(), 60, 1, false, false));
                }
            });
        } else if (effect == ApocalypsenowModMobEffects.INFECTION.get()) {
            enqueueDelayed(20, () -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide()) {
                    return;
                }
                if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                        || !isModConfigTrue(ApocalypsenowconfigurationConfiguration.INFECTION_EFFECT, true)) {
                    return;
                }
                if (!entity.hasEffect(ApocalypsenowModMobEffects.ANTIBIOTICSEFFECT.get())) {
                    entity.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.POSINFECTIONEFFECT.get(), 60, 1, false, false));
                }
            });
        } else if (effect == ApocalypsenowModMobEffects.PAIN.get()) {
            enqueueDelayed(20, () -> {
                if (!entity.isAlive() || entity.isRemoved() || entity.level().isClientSide()) {
                    return;
                }
                if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                        || !isModConfigTrue(ApocalypsenowconfigurationConfiguration.PAIN_EFFECT, true)) {
                    return;
                }
                if (!entity.hasEffect(ApocalypsenowModMobEffects.PAINKILLERSEFFECT.get())) {
                    entity.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.POSPAIN.get(), 120, 1, false, false));
                }
            });
        } else if (effect == ApocalypsenowModMobEffects.SPLINTEDLEG.get()) {
            enqueueEndOfTick(() -> {
                if (!entity.isAlive() || entity.isRemoved() || !(entity.level() instanceof ServerLevel serverLevel)) {
                    return;
                }
                // 保持正常 5 分钟自然消失周期，禁止调用 setUnlimitedLifetime 造成永存实体垃圾
                ItemEntity plank = new ItemEntity(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(ApocalypsenowModItems.PLANK.get()));
                plank.setPickUpDelay(10);
                serverLevel.addFreshEntity(plank);
            });
        } else if (effect == ApocalypsenowModMobEffects.BANDAGED.get()) {
            enqueueEndOfTick(() -> {
                if (entity instanceof Player player && player.isAlive() && !player.level().isClientSide()) {
                    ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ApocalypsenowModItems.BLOODYBANDAGES.get(), 1));
                }
            });
        } else if (effect == ApocalypsenowModMobEffects.BANDAGEDD.get()) {
            enqueueEndOfTick(() -> {
                if (entity instanceof Player player && player.isAlive() && !player.level().isClientSide()) {
                    ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ApocalypsenowModItems.BLOODYRAGS.get(), 1));
                }
            });
        }
    }

    // ==================== 1. 家具扳手刷物与空音效崩溃修复 ====================

    /**
     * 安全执行家具扳手方块变体轮换：仅服务端执行，切换带容器金属货架前先清战利品表与槽位再换块，杜绝整箱翻倍刷物。
     */
    public static void handleFurnitureWrench(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (world == null || entity == null || world.isClientSide()) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState oldState = world.getBlockState(pos);
        Block oldBlock = oldState.getBlock();

        // 金属货架 6 态循环与木板 5 态循环（保留原有方块状态属性与容器 NBT）
        Block nextPreserveBlock = getNextFurniturePreserveBlock(oldBlock);
        if (nextPreserveBlock != null) {
            BlockState newState = copyBlockProperties(oldState, nextPreserveBlock.defaultBlockState());
            BlockEntity oldBe = world.getBlockEntity(pos);
            CompoundTag savedTag = null;
            if (oldBe != null) {
                savedTag = oldBe.saveWithFullMetadata();
                savedTag.remove("id");
                // 先清空未解包战利品表与容器槽位，阻止旧方块 onRemove 调 Containers.dropContents 喷出重复物品
                if (oldBe instanceof RandomizableContainerBlockEntity randomizable) {
                    randomizable.setLootTable(null, 0L);
                }
                if (oldBe instanceof Clearable clearable) {
                    clearable.clearContent();
                }
                if (oldBe instanceof Container container) {
                    for (int i = 0; i < container.getContainerSize(); i++) {
                        if (!container.getItem(i).isEmpty()) {
                            container.setItem(i, ItemStack.EMPTY);
                        }
                    }
                }
                oldBe.setRemoved();
            }
            world.setBlock(pos, newState, 3);
            if (savedTag != null) {
                BlockEntity newBe = world.getBlockEntity(pos);
                if (newBe != null) {
                    try {
                        newBe.load(savedTag);
                        newBe.setChanged();
                        if (world instanceof Level level) {
                            level.sendBlockUpdated(pos, newState, newState, 3);
                        }
                    } catch (Exception e) {
                        ApocalypseNowBugFixMod.LOGGER.warn("Failed to restore BlockEntity NBT after furniture wrench swap at {}", pos, e);
                    }
                }
            }
            return;
        }

        // 纸垃圾 5 态循环（按玩家水平朝向设置新状态方向）
        Block nextPaperBlock = getNextPaperTrashBlock(oldBlock);
        if (nextPaperBlock != null) {
            Direction facing = entity.getDirection();
            BlockState newState = applyFacingOrAxis(nextPaperBlock.defaultBlockState(), facing);
            world.setBlock(pos, newState, 3);
        }
    }

    @Nullable
    private static Block getNextFurniturePreserveBlock(Block block) {
        if (block == ApocalypsenowModBlocks.METAL_SHELVES.get()) {
            return ApocalypsenowModBlocks.METAL_SHELVELS_TWO.get();
        }
        if (block == ApocalypsenowModBlocks.METAL_SHELVELS_TWO.get()) {
            return ApocalypsenowModBlocks.METAL_SHELVES_THREE.get();
        }
        if (block == ApocalypsenowModBlocks.METAL_SHELVES_THREE.get()) {
            return ApocalypsenowModBlocks.METELSHELVESFOUR.get();
        }
        if (block == ApocalypsenowModBlocks.METELSHELVESFOUR.get()) {
            return ApocalypsenowModBlocks.METALSHELVESONE.get();
        }
        if (block == ApocalypsenowModBlocks.METALSHELVESONE.get()) {
            return ApocalypsenowModBlocks.METALSHELVESFIVE.get();
        }
        if (block == ApocalypsenowModBlocks.METALSHELVESFIVE.get()) {
            return ApocalypsenowModBlocks.METAL_SHELVES.get();
        }
        if (block == ApocalypsenowModBlocks.PLANKS_A.get()) {
            return ApocalypsenowModBlocks.PLANKSB.get();
        }
        if (block == ApocalypsenowModBlocks.PLANKSB.get()) {
            return ApocalypsenowModBlocks.PLANKSC.get();
        }
        if (block == ApocalypsenowModBlocks.PLANKSC.get()) {
            return ApocalypsenowModBlocks.PLANKSD.get();
        }
        if (block == ApocalypsenowModBlocks.PLANKSD.get()) {
            return ApocalypsenowModBlocks.PLANKSE.get();
        }
        if (block == ApocalypsenowModBlocks.PLANKSE.get()) {
            return ApocalypsenowModBlocks.PLANKS_A.get();
        }
        return null;
    }

    @Nullable
    private static Block getNextPaperTrashBlock(Block block) {
        if (block == ApocalypsenowModBlocks.PAPERTRASH.get()) {
            return ApocalypsenowModBlocks.PAPERSTRASH.get();
        }
        if (block == ApocalypsenowModBlocks.PAPERSTRASH.get()) {
            return ApocalypsenowModBlocks.PAPERTRASHVARIANT.get();
        }
        if (block == ApocalypsenowModBlocks.PAPERTRASHVARIANT.get()) {
            return ApocalypsenowModBlocks.PAPERSTRASHVARIANT_2.get();
        }
        if (block == ApocalypsenowModBlocks.PAPERSTRASHVARIANT_2.get()) {
            return ApocalypsenowModBlocks.PAPERSVARIANT_2.get();
        }
        if (block == ApocalypsenowModBlocks.PAPERSVARIANT_2.get()) {
            return ApocalypsenowModBlocks.PAPERTRASH.get();
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState copyBlockProperties(BlockState source, BlockState target) {
        BlockState result = target;
        for (Map.Entry<Property<?>, Comparable<?>> entry : source.getValues().entrySet()) {
            Property<?> prop = result.getBlock().getStateDefinition().getProperty(entry.getKey().getName());
            if (prop != null && result.hasProperty(prop)) {
                try {
                    result = result.setValue((Property) prop, (Comparable) entry.getValue());
                } catch (Exception ignored) {
                    // 忽略新旧方块属性枚举不兼容时的单属性拷贝
                }
            }
        }
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState applyFacingOrAxis(BlockState state, Direction direction) {
        Property<?> prop = state.getBlock().getStateDefinition().getProperty("facing");
        if (prop instanceof DirectionProperty dp && dp.getPossibleValues().contains(direction)) {
            return state.setValue(dp, direction);
        }
        prop = state.getBlock().getStateDefinition().getProperty("axis");
        if (prop instanceof EnumProperty ep && ep.getPossibleValues().contains(direction.getAxis())) {
            return state.setValue(ep, direction.getAxis());
        }
        return state;
    }

    /**
     * 平底锅命中音效安全替代实现（原 apocalypsenow:panhitting 未注册导致返回 null 必崩），仅服务端播音。
     */
    public static void playSafePanHitSound(LevelAccessor world, double x, double y, double z) {
        if (world instanceof Level level && !level.isClientSide()) {
            level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45F, 1.6F);
        }
    }

    /**
     * 骨折触发音效安全替代实现（原 apocalypsenow:bonebreaking 未注册导致返回 null 必崩），仅服务端播音。
     */
    public static void playSafeBoneBreakSound(LevelAccessor world, double x, double y, double z) {
        if (world instanceof Level level && !level.isClientSide()) {
            level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.SKELETON_HURT, SoundSource.NEUTRAL, 1.0F, 0.85F);
        }
    }

    // ==================== 2. 药水主动刻 CME 消除与节流续期 ====================

    /**
     * 头盔类夜视效果安全刻逻辑：剩余低于 210 刻再续期至 240 刻（防闪烁与刷包），脱盔后延至本刻末尾安全移除防 CME。
     */
    public static void tickNightVisionHelmetEffect(Entity entity, Item requiredHelmet, MobEffect selfEffect, int nightVisionAmp) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        ItemStack head = living.getItemBySlot(EquipmentSlot.HEAD);
        if (head.getItem() != requiredHelmet) {
            enqueueSafeRemoveEffect(living, selfEffect);
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.NIGHT_VISION, 240, nightVisionAmp, 210);
    }

    /**
     * 占位效果类夜视（Curios 夜视仪）安全刻逻辑：失去占位效果后延至本刻末尾移除，否则 240 刻节流续期。
     */
    public static void tickNightVisionPlaceholderEffect(Entity entity, MobEffect placeholderEffect, MobEffect selfEffect, int nightVisionAmp) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (!living.hasEffect(placeholderEffect)) {
            enqueueSafeRemoveEffect(living, selfEffect);
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.NIGHT_VISION, 240, nightVisionAmp, 210);
    }

    /**
     * 行走状态解除站岗效果：仅服务端、先判持有 ONGUARD 再延至本刻末尾移除，彻底消除 CME 与每刻移除事件风暴。
     */
    public static void tickWalkingEffect(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        MobEffect onGuard = ApocalypsenowModMobEffects.ONGUARD.get();
        if (living.hasEffect(onGuard)) {
            enqueueSafeRemoveEffect(living, onGuard);
        }
    }

    /**
     * 站岗效果安全节流续期：不再每刻刷同步包，且续期延至本刻末尾防并发修改异常。
     */
    public static void tickOnguardEffect(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.MOVEMENT_SLOWDOWN, 40, 10, 15);
        enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.ONGUARD.get(), 40, 1, 15);
    }

    /**
     * 尸变持续刻逻辑：彻底移除每刻压入 24000 刻秒杀闭包的队列核爆，仅节流维持虚弱与饥饿，致命结算交由自然到期事件触发。
     */
    public static void tickZombificationEffect(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.WEAKNESS, 60, 1, 20);
        enqueueThrottledAddEffect(living, MobEffects.HUNGER, 60, 1, 20);
    }

    /**
     * 骨折持续刻逻辑：禁止冲刺，节流续期缓慢/虚弱，且仅服务端在困难难度按概率扣血。
     */
    public static void tickBrokenlegEffect(LevelAccessor world, Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        living.setSprinting(false);
        if (living.level().isClientSide()) {
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.MOVEMENT_SLOWDOWN, 40, 4, 15);
        enqueueThrottledAddEffect(living, MobEffects.WEAKNESS, 40, 4, 15);
        if (world != null && world.getDifficulty() == Difficulty.HARD && living.getRandom().nextDouble() < 0.1D) {
            living.hurt(living.level().damageSources().generic(), 0.1F);
        }
    }

    /**
     * 感染持续刻逻辑：仅服务端节流续期虚弱与饥饿。
     */
    public static void tickInfectionEffect(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.WEAKNESS, 40, 1, 15);
        enqueueThrottledAddEffect(living, MobEffects.HUNGER, 40, 1, 15);
    }

    /**
     * 辐射病持续刻逻辑：仅服务端节流续期发光，无防毒面具时仅服务端结算辐射伤害。
     */
    public static void tickRadiationsicknessEffect(LevelAccessor world, Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.GLOWING, 80, 1, 30);
        if (!living.hasEffect(ApocalypsenowModMobEffects.GASMASKEFFECT.get()) && !isCreativeOrSpectator(living)) {
            living.hurt(living.level().damageSources().generic(), 3.0F);
        }
    }

    /**
     * 胡椒喷雾持续刻逻辑：仅服务端节流续期失明与疼痛。
     */
    public static void tickPeppersprayEffect(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        enqueueThrottledAddEffect(living, MobEffects.BLINDNESS, 40, 1, 15);
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.PAIN_EFFECT, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.PAIN.get(), 40, 1, 15);
        }
    }

    /**
     * 流血持续刻逻辑：补齐服务端守卫，避免客户端裸执行 hurt。
     */
    public static void tickBleedingEffect(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null || world == null || world.isClientSide() || !entity.isAlive()) {
            return;
        }
        if (world instanceof ServerLevel serverLevel && serverLevel.getRandom().nextDouble() < 0.2D) {
            serverLevel.sendParticles(ApocalypsenowModParticleTypes.BLOOD.get(), x + 0.2D, y, z + 0.1D, 4, -0.2D, 0.5D, 0.2D, 0.2D);
        }
        if (entity instanceof LivingEntity living && !isCreativeOrSpectator(living) && living.getRandom().nextDouble() < 0.5D) {
            living.hurt(living.level().damageSources().generic(), 0.2F);
        }
    }

    /**
     * 电击持续刻逻辑：补齐服务端守卫。
     */
    public static void tickElectricalDamageEffect(LevelAccessor world, Entity entity) {
        if (entity == null || world == null || world.isClientSide() || !entity.isAlive() || isCreativeOrSpectator(entity)) {
            return;
        }
        entity.hurt(entity.level().damageSources().lightningBolt(), 0.5F);
    }

    /**
     * 疼痛持续刻逻辑：补齐服务端守卫并节流，避免双端每刻空刷 0 伤害受击事件。
     */
    public static void tickPainEffect(LevelAccessor world, Entity entity) {
        if (entity == null || world == null || world.isClientSide() || !entity.isAlive() || isCreativeOrSpectator(entity)) {
            return;
        }
        if (entity.tickCount % 10 == 0 && entity instanceof LivingEntity living && living.getRandom().nextDouble() < 0.2D) {
            living.hurt(living.level().damageSources().generic(), 0.0F);
        }
    }

    /**
     * 各类 Pos* 恢复判定状态机的统一安全刻处理：
     * 1. Posbleeding 同时识别 BANDAGED、BANDAGEDD 与 SUTUREEFFECT，根治针线缝合反致流血；
     * 2. 有治疗保护时节流发送可翻译提示，不再每刻刷包；
     * 3. 无治疗保护时通过刻末队列节流重施对应负面效果，消除 CME 与刷包。
     */
    public static void tickPosBleeding(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (hasBandageProtection(living) || living.hasEffect(ApocalypsenowModMobEffects.SUTUREEFFECT.get())) {
            sendThrottledActionBar(living, "I Lost some blood...");
            return;
        }
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.BLEEDING.get(), 700, 1, 40);
        }
    }

    public static void tickPosSevereBleeding(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (living.hasEffect(ApocalypsenowModMobEffects.SUTUREEFFECT.get()) || living.hasEffect(ApocalypsenowModMobEffects.BANDAGED.get())) {
            sendThrottledActionBar(living, "I Lost a lot of blood...");
            return;
        }
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.SEVERE_BLEEDING_EFFECT, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.SEVEREBLEEDING.get(), 700, 1, 40);
        }
    }

    public static void tickPosBrokenLeg(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (living.hasEffect(ApocalypsenowModMobEffects.SPLINTEDLEG.get())) {
            sendThrottledActionBar(living, "My leg is better...");
            return;
        }
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.BROKEN_LEG, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.BROKENLEG.get(), 999, 1, 40);
        }
    }

    public static void tickPosInfection(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (living.hasEffect(ApocalypsenowModMobEffects.ANTIBIOTICSEFFECT.get())) {
            sendThrottledActionBar(living, "The antibiotics are working...");
            return;
        }
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.INFECTION_EFFECT, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.INFECTION.get(), 700, 1, 40);
        }
    }

    public static void tickPosPain(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (living.hasEffect(ApocalypsenowModMobEffects.PAINKILLERSEFFECT.get())) {
            sendThrottledActionBar(living, "The pain is going away...");
            return;
        }
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.PAIN_EFFECT, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.PAIN.get(), 60, 1, 15);
        }
    }

    public static void tickPosScratch(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (hasBandageProtection(living)) {
            sendThrottledActionBar(living, "that should fix the scratch...");
            return;
        }
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.SCRATCH_EFFECT, true)) {
            enqueueThrottledAddEffect(living, ApocalypsenowModMobEffects.SCRATCH.get(), 500, 1, 40);
        }
    }

    /**
     * 激活捕兽夹踩踏安全处理：仅服务端、仅活体且跳过创造/旁观者、节流定身与流血，并对 200 刻复位任务按坐标去重。
     */
    public static void handleBeartrapActivatedWalk(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (isCreativeOrSpectator(living)) {
            return;
        }
        // 节流定身缓慢（剩余低于 20 刻再续期至 40 刻），不再每刻双回调刷包
        addThrottledEffectDirect(living, MobEffects.MOVEMENT_SLOWDOWN, 40, 244, 20);

        // 每 10 刻结算一次 0.5 夹伤，避免 entityInside 与 stepOn 双重高频扣血
        if (living.tickCount % 10 == 0) {
            living.hurt(serverLevel.damageSources().generic(), 0.5F);
        }

        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.BLEEDING_EFFECT, true)) {
            addThrottledEffectDirect(living, ApocalypsenowModMobEffects.BLEEDING.get(), 240, 1, 80);
        }

        // 按维度与坐标去重：同一个捕兽夹同时最多排队 1 个 200 刻复位任务
        BlockPos pos = BlockPos.containing(x, y, z);
        BeartrapKey key = new BeartrapKey(serverLevel.dimension(), pos.immutable());
        if (PENDING_BEARTRAP_RESETS.add(key)) {
            enqueueDelayed(200, () -> {
                PENDING_BEARTRAP_RESETS.remove(key);
                MinecraftServer server = serverLevel.getServer();
                ServerLevel targetLevel = server.getLevel(key.dimension());
                if (targetLevel == null || !targetLevel.isLoaded(key.pos())) {
                    return;
                }
                if (targetLevel.getBlockState(key.pos()).getBlock() == ApocalypsenowModBlocks.BEARTRAPACTIVATED.get()) {
                    targetLevel.setBlock(key.pos(), ApocalypsenowModBlocks.BEARTRAPNEUTRAL.get().defaultBlockState(), 3);
                }
            });
        }
    }

    // ==================== 3. 医疗物品链与战斗事件修复 ====================

    /**
     * 止痛药修复：回血改为 min(maxHealth, health + 3.0F)，先缓存冷却物品再消耗，清除 PAIN 与 POSPAIN。
     */
    public static void handlePainKillers(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.PAIN_KILLERS.get());
        consumeSingleItem(living, itemstack, ApocalypsenowModItems.PAIN_KILLERS.get());
        addPlayerCooldown(living, cooldownItem, 200);
        living.setHealth(Math.min(living.getMaxHealth(), living.getHealth() + 3.0F));
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.PAINKILLERSEFFECT.get(), 800, 1, false, false));
        living.removeEffect(ApocalypsenowModMobEffects.PAIN.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSPAIN.get());
    }

    /**
     * 针线缝合修复：仅服务端执行，先清除流血与重度流血，延时施加 SUTUREEFFECT 与对应 Pos 状态（已修复 Posbleeding 识别 SUTUREEFFECT）。
     */
    public static void handleStringAndNeedle(LevelAccessor world, Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        boolean hasSevere = living.hasEffect(ApocalypsenowModMobEffects.SEVEREBLEEDING.get());
        boolean hasBleed = living.hasEffect(ApocalypsenowModMobEffects.BLEEDING.get());
        if (!hasSevere && !hasBleed) {
            return;
        }
        consumeSingleItem(living, ItemStack.EMPTY, ApocalypsenowModItems.STRINGANDNEEDLE.get());
        living.removeEffect(ApocalypsenowModMobEffects.SEVEREBLEEDING.get());
        living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
        // 立刻授予缝合保护，防止 20 刻内空窗期触发旧 Posbleeding
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.SUTUREEFFECT.get(), 320, 1, false, false));
        enqueueDelayed(20, () -> {
            if (!living.isAlive() || living.isRemoved() || living.level().isClientSide()) {
                return;
            }
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.SUTUREEFFECT.get(), 300, 1, false, false));
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.POSBLEEDING.get(), 300, 1, false, false));
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.POSSEVEREBLEEDING.get(), 300, 1, false, false));
        });
    }

    /**
     * 缝合包修复：先缓存物品再扣物品再加冷却，安全回血，服务端清除流血/抓伤/重度流血并施加缝合与包扎效果。
     */
    public static void handleSutureKit(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.SUTUREKIT.get());
        consumeSingleItem(living, itemstack, ApocalypsenowModItems.SUTUREKIT.get());
        living.setHealth(Math.min(living.getMaxHealth(), living.getHealth() + 20.0F));
        addPlayerCooldown(living, cooldownItem, 700);
        living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, false, false));
        living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
        living.removeEffect(ApocalypsenowModMobEffects.SCRATCH.get());
        living.removeEffect(ApocalypsenowModMobEffects.SEVEREBLEEDING.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSBLEEDING.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSSCRATCH.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSSEVEREBLEEDING.get());
        enqueueDelayed(20, () -> {
            if (!living.isAlive() || living.isRemoved() || living.level().isClientSide()) {
                return;
            }
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.SUTUREEFFECT.get(), 300, 1, false, false));
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGED.get(), 300, 1, false, false));
        });
    }

    /**
     * 吗啡修复：移除 PAIN 时同步清除 POSPAIN 并授予 PAINKILLERSEFFECT，彻底打破疼痛死循环。
     */
    public static void handleMorphine(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        consumeSingleItem(living, ItemStack.EMPTY, ApocalypsenowModItems.MORPHINE.get());
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 700, 3, false, false));
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.PAINKILLERSEFFECT.get(), 700, 1, false, false));
        living.removeEffect(ApocalypsenowModMobEffects.PAIN.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSPAIN.get());
    }

    /**
     * 洁净破布修复：统一施加 BANDAGEDD（到期返血破布），治疗感染时同步清除 POSINFECTIONEFFECT 并施加 ANTIBIOTICSEFFECT，先缓存物品再冷却。
     */
    public static void handleCleanRags(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.CLEANRAGS.get());
        boolean healedSpecial = false;

        if (living.hasEffect(ApocalypsenowModMobEffects.BLEEDING.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSBLEEDING.get());
            healedSpecial = true;
        } else if (living.hasEffect(ApocalypsenowModMobEffects.SCRATCH.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.SCRATCH.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSSCRATCH.get());
            healedSpecial = true;
        } else if (living.hasEffect(ApocalypsenowModMobEffects.BITE.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
            healedSpecial = true;
        } else if (living.hasEffect(ApocalypsenowModMobEffects.INFECTION.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ANTIBIOTICSEFFECT.get(), 120, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.INFECTION.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSINFECTIONEFFECT.get());
            healedSpecial = true;
        }

        consumeSingleItem(living, itemstack, ApocalypsenowModItems.CLEANRAGS.get());
        addPlayerCooldown(living, cooldownItem, 70);
        living.setHealth(Math.min(living.getMaxHealth(), living.getHealth() + 3.0F));
        if (!healedSpecial) {
            living.removeEffect(ApocalypsenowModMobEffects.POSBLEEDING.get());
        }
    }

    /**
     * 绷带修复：先缓存物品再消耗再加冷却，清除对应流血/抓伤与残留 Pos 状态，且仅服务端执行。
     */
    public static void handleBandage(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.BANDAGE.get());

        if (living.hasEffect(ApocalypsenowModMobEffects.BLEEDING.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGED.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSBLEEDING.get());
        } else if (living.hasEffect(ApocalypsenowModMobEffects.SCRATCH.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGED.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.SCRATCH.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSSCRATCH.get());
        } else if (living.hasEffect(ApocalypsenowModMobEffects.BITE.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGED.get(), 900, 1, false, false));
        } else if (living.hasEffect(ApocalypsenowModMobEffects.SEVEREBLEEDING.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGED.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.SEVEREBLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.SCRATCH.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSSEVEREBLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSBLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSSCRATCH.get());
        }

        consumeSingleItem(living, itemstack, ApocalypsenowModItems.BANDAGE.get());
        addPlayerCooldown(living, cooldownItem, 70);
        living.setHealth(Math.min(living.getMaxHealth(), living.getHealth() + 4.0F));
    }

    /**
     * 破布修复：统一施加 BANDAGEDD（不再刷血绷带），先缓存物品再冷却，仅服务端执行。
     */
    public static void handleRags(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.RAGS.get());

        if (living.hasEffect(ApocalypsenowModMobEffects.BLEEDING.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSBLEEDING.get());
        } else if (living.hasEffect(ApocalypsenowModMobEffects.SCRATCH.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
            living.removeEffect(ApocalypsenowModMobEffects.BLEEDING.get());
            living.removeEffect(ApocalypsenowModMobEffects.SCRATCH.get());
            living.removeEffect(ApocalypsenowModMobEffects.POSSCRATCH.get());
        } else if (living.hasEffect(ApocalypsenowModMobEffects.BITE.get())) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BANDAGEDD.get(), 900, 1, false, false));
        }

        consumeSingleItem(living, itemstack, ApocalypsenowModItems.RAGS.get());
        addPlayerCooldown(living, cooldownItem, 70);
        living.setHealth(Math.min(living.getMaxHealth(), living.getHealth() + 2.0F));
    }

    /**
     * 生理盐水修复：必须确实处于 INFECTION 且等级 <= 1 才消耗与治疗，避免未感染时默认 0 <= 1 白白消耗。
     */
    public static void handleSaline(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        MobEffectInstance infection = living.getEffect(ApocalypsenowModMobEffects.INFECTION.get());
        if (infection == null || infection.getAmplifier() > 1) {
            return;
        }
        living.removeEffect(ApocalypsenowModMobEffects.INFECTION.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSINFECTIONEFFECT.get());
        consumeSingleItem(living, ItemStack.EMPTY, ApocalypsenowModItems.SALINE.get());
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ANTIBIOTICSEFFECT.get(), 120, 1, false, false));
    }

    /**
     * 抗生素修复：仅服务端消耗，移除感染并同步清除 POSINFECTIONEFFECT，授予抗生素保护。
     */
    public static void handleAntibiotics(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        consumeSingleItem(living, ItemStack.EMPTY, ApocalypsenowModItems.ANTIBIOTICS.get());
        living.removeEffect(ApocalypsenowModMobEffects.INFECTION.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSINFECTIONEFFECT.get());
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ANTIBIOTICSEFFECT.get(), 120, 1, false, false));
    }

    /**
     * 自制抗生素修复：仅服务端执行，先缓存冷却物品再消耗，清除感染与残留 Pos 状态。
     */
    public static void handleHomemadeAntibiotics(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.HOMEMADEANTIBIOTICS.get());
        addPlayerCooldown(living, cooldownItem, 70);
        consumeSingleItem(living, itemstack, ApocalypsenowModItems.HOMEMADEANTIBIOTICS.get());
        living.removeEffect(ApocalypsenowModMobEffects.INFECTION.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSINFECTIONEFFECT.get());
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ANTIBIOTICSEFFECT.get(), 120, 1, false, false));
    }

    /**
     * 夹板修复：先缓存物品再消耗再加冷却，清除 BROKENLEG 与 POSBROKENLEG，仅服务端按配置概率触发疼痛。
     */
    public static void handleSplint(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (!living.hasEffect(ApocalypsenowModMobEffects.BROKENLEG.get())) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.SPLINT.get());
        living.removeEffect(ApocalypsenowModMobEffects.BROKENLEG.get());
        living.removeEffect(ApocalypsenowModMobEffects.POSBROKENLEG.get());
        consumeSingleItem(living, itemstack, ApocalypsenowModItems.SPLINT.get());
        living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.SPLINTEDLEG.get(), 120, 1, false, false));
        addPlayerCooldown(living, cooldownItem, 900);
        if (isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                && isModConfigTrue(ApocalypsenowconfigurationConfiguration.PAIN_EFFECT, true)
                && living.getRandom().nextDouble() < 0.2D) {
            living.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.PAIN.get(), 900, 1, false, false));
        }
    }

    /**
     * 空血袋修复：仅服务端执行，先缓存冷却物品再消耗，避免最后 1 个空血袋给空气加冷却。
     */
    public static void handleEmptyBloodBag(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Item cooldownItem = resolveCooldownItem(itemstack, ApocalypsenowModItems.EMPTYBLOODBAG.get());
        consumeSingleItem(living, itemstack, ApocalypsenowModItems.EMPTYBLOODBAG.get());
        if (!isCreativeOrSpectator(living)) {
            living.hurt(living.level().damageSources().generic(), 1.0F);
        }
        if (living instanceof Player player && player.isAlive()) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ApocalypsenowModItems.BLOODBAG.get(), 1));
        }
        addPlayerCooldown(living, cooldownItem, 700);
    }

    /**
     * 注射器抽血修复：仅服务端执行，延时发放血针前检查玩家存活状态。
     */
    public static void handleSyringe(LevelAccessor world, Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (!isCreativeOrSpectator(living)) {
            living.hurt(living.level().damageSources().generic(), 3.0F);
        }
        consumeSingleItem(living, ItemStack.EMPTY, ApocalypsenowModItems.SYRINGE.get());
        enqueueDelayed(20, () -> {
            if (living instanceof Player player && player.isAlive() && !player.isRemoved() && !player.level().isClientSide()) {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ApocalypsenowModItems.BLOODSYRINGE.get(), 1));
            }
        });
    }

    /**
     * 安全物品冷却：当物品栈已消耗为空（Items.AIR）时回退至对应真实物品实例，杜绝给空气加冷却（MCR-23）。
     */
    public static void handleSafeItemCooldown(Entity entity, ItemStack itemstack, Item fallbackItem, int cooldownTicks) {
        if (!(entity instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        Item target = resolveCooldownItem(itemstack, fallbackItem);
        if (target != Items.AIR) {
            player.getCooldowns().addCooldown(target, cooldownTicks);
        }
    }

    /**
     * 感染判定事件前置守卫：仅服务端生效，跳过已取消事件、无攻击源/自伤、无敌免疫、创造/旁观者与举盾格挡玩家。
     */
    public static boolean shouldSkipInfectionApply(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || event.getEntity() == null || event.getSource() == null) {
            return true;
        }
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || !victim.isAlive()) {
            return true;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || attacker == victim) {
            return true;
        }
        if (victim.isInvulnerableTo(event.getSource())) {
            return true;
        }
        if (victim instanceof Player player) {
            return player.isCreative() || player.isSpectator() || player.isBlocking();
        }
        return false;
    }

    /**
     * 真实摔落伤害判定：仅当事件为未取消的 DamageTypes.FALL 时才根据扣血后预期血量判定，彻底消除任意攻击误触发与满血摔落不判定。
     */
    public static boolean evaluateFallDamage(@Nullable Event event, LevelAccessor world, Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        if (event instanceof LivingAttackEvent attackEvent) {
            if (attackEvent.isCanceled() || attackEvent.getSource() == null || !attackEvent.getSource().is(DamageTypes.FALL)) {
                return false;
            }
            if (living.level().isClientSide() || isCreativeOrSpectator(living)) {
                return false;
            }
            float expectedHealth = living.getHealth() - attackEvent.getAmount();
            return attackEvent.getAmount() > 0.0F && expectedHealth < 8.0F;
        }
        // 外部直接调用 execute(world, entity) 时依据当前 fallDistance 计算扣血后预期血量
        if (living.fallDistance <= 3.0F || isCreativeOrSpectator(living)) {
            return false;
        }
        float expectedDamage = calculateExpectedFallDamage(living, living.fallDistance, 1.0F);
        return expectedDamage > 0.0F && (living.getHealth() - expectedDamage) < 8.0F;
    }

    /**
     * 落地骨折事件完整修复：仅服务端、未取消事件、生存/冒险玩家、非粘液块/水中/缓降，按实际预期扣血后血量或高坠伤害判定骨折。
     */
    public static void handleBrokenLegOnFall(LivingFallEvent event) {
        if (event == null || event.isCanceled() || !(event.getEntity() instanceof Player player)) {
            return;
        }
        Level level = player.level();
        if (level.isClientSide() || !player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.ENABLES_ALL_EFFECTS, true)
                || !isModConfigTrue(ApocalypsenowconfigurationConfiguration.BROKEN_LEG, true)) {
            return;
        }
        float distance = event.getDistance();
        float multiplier = event.getDamageMultiplier();
        if (distance <= 9.0F || multiplier <= 0.0F) {
            return;
        }
        if (player.isInWater() || player.hasEffect(MobEffects.SLOW_FALLING)) {
            return;
        }
        BlockPos below = BlockPos.containing(player.getX(), player.getY() - 1.0D, player.getZ());
        if (level.getBlockState(below).is(Blocks.SLIME_BLOCK)) {
            return;
        }
        float expectedDamage = calculateExpectedFallDamage(player, distance, multiplier);
        if (expectedDamage <= 0.0F) {
            return;
        }
        // 扣血后预期血量低于 8 点（或单次真实摔落伤害 >= 12 点）即触发骨折
        float expectedHealth = player.getHealth() - expectedDamage;
        if (expectedHealth < 8.0F || expectedDamage >= 12.0F) {
            player.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.BROKENLEG.get(), 99999, 0, false, false));
        }
    }

    private static float calculateExpectedFallDamage(LivingEntity living, float distance, float multiplier) {
        MobEffectInstance jump = living.getEffect(MobEffects.JUMP);
        float jumpOffset = jump == null ? 0.0F : (float) (jump.getAmplifier() + 1);
        return Math.max(0.0F, (distance - 3.0F - jumpOffset) * multiplier);
    }

    // ==================== 4. 水壶、电锯、装备刻节流、进度与本地化 ====================

    /**
     * 水壶灌水修复：加服务端守卫，灌水前检查 damageValue > 0 防止耐久为负无限蓄水，删除重复死分支并使用可翻译提示。
     */
    public static void handleFullCanteen(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (world == null || world.isClientSide() || entity == null || itemstack == null) {
            return;
        }
        BlockPos clicked = BlockPos.containing(x, y, z);
        BlockPos above = BlockPos.containing(x, y + 1.0D, z);
        boolean hasWater = world.getBlockState(above).is(Blocks.WATER)
                || world.getFluidState(above).is(FluidTags.WATER)
                || world.getBlockState(clicked).is(Blocks.WATER)
                || world.getFluidState(clicked).is(FluidTags.WATER);

        if (hasWater) {
            if (itemstack.getDamageValue() > 0) {
                itemstack.setDamageValue(itemstack.getDamageValue() - 1);
                if (world instanceof Level level) {
                    level.playSound(null, clicked, SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }
            }
            return;
        }

        if (entity instanceof Player player) {
            RandomSource random = player.getRandom();
            String msg = CANTEEN_NO_WATER_LITERALS[random.nextInt(CANTEEN_NO_WATER_LITERALS.length)];
            player.displayClientMessage(localizeMessage(msg), true);
        }
    }

    /**
     * 军用水壶与铁水壶饮用修复：仅服务端扣耐久与回饱食，钳制饥饿值 <= 20 与饱和度 <= 饥饿值，仅服务端播音与可翻译提示。
     */
    public static void handleDrinkCanteen(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack, int maxUsableDamage, int cooldownTicks) {
        if (world == null || world.isClientSide() || !(entity instanceof Player player) || itemstack == null) {
            return;
        }
        if (itemstack.getDamageValue() >= maxUsableDamage) {
            player.displayClientMessage(localizeMessage("This is Empty..."), true);
            return;
        }
        FoodData foodData = player.getFoodData();
        if (foodData.getFoodLevel() >= 20) {
            String msg = CANTEEN_FULL_LITERALS[player.getRandom().nextInt(CANTEEN_FULL_LITERALS.length)];
            player.displayClientMessage(localizeMessage(msg), true);
            return;
        }

        Item cooldownItem = itemstack.getItem();
        if (!player.getAbilities().instabuild) {
            if (player instanceof ServerPlayer serverPlayer) {
                if (itemstack.hurt(1, serverPlayer.getRandom(), serverPlayer)) {
                    itemstack.shrink(1);
                    itemstack.setDamageValue(0);
                }
            } else {
                itemstack.setDamageValue(itemstack.getDamageValue() + 1);
            }
        }
        int newFood = Math.min(20, foodData.getFoodLevel() + 3);
        foodData.setFoodLevel(newFood);
        foodData.setSaturation(Math.min((float) newFood, foodData.getSaturationLevel() + 0.3F));

        if (world instanceof Level level) {
            level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.5F, 0.9F);
        }
        if (cooldownItem != Items.AIR) {
            player.getCooldowns().addCooldown(cooldownItem, cooldownTicks);
        }
    }

    /**
     * 电锯挥击空气修复：修正 Z 轴错用 lookAngle.x 为 lookAngle.z，仅扫描 LivingEntity 不砍毁掉落物与画框，归属攻击者并单次扣耐久。
     */
    public static void handleChainsawAir(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null) {
            return;
        }
        Vec3 look = entity.getLookAngle();
        Vec3 center = new Vec3(x + look.x, y, z + look.z);
        AABB box = new AABB(center, center).inflate(1.5D);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                box,
                target -> target != entity && target.isAlive() && !isCreativeOrSpectator(target)
        );

        DamageSource source;
        if (entity instanceof Player player) {
            source = serverLevel.damageSources().playerAttack(player);
        } else if (entity instanceof LivingEntity livingAttacker) {
            source = serverLevel.damageSources().mobAttack(livingAttacker);
        } else {
            source = serverLevel.damageSources().generic();
        }

        boolean hitAny = false;
        for (LivingEntity target : targets) {
            if (target.hurt(source, 11.0F)) {
                hitAny = true;
            }
        }

        if (hitAny && entity instanceof LivingEntity livingAttacker && !isCreativeOrSpectator(livingAttacker)) {
            itemstack.hurtAndBreak(1, livingAttacker, attacker -> attacker.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }

        SoundEvent sawSound = ApocalypsenowModSounds.CHAINSAW_NEW.get();
        if (sawSound != null) {
            serverLevel.playSound(null, BlockPos.containing(x, y, z), sawSound, SoundSource.PLAYERS, 0.5F, 1.0F);
        }
        serverLevel.sendParticles(ApocalypsenowModParticleTypes.SMOKE_1.get(), x, y + 1.0D, z, 2, 0.1D, 0.2D, 0.1D, 0.05D);
    }

    /**
     * 电锯右键方块修复：仅服务端执行，合并分支，修正 mod:chainsaw 为 apocalypsenow:chainsaw，并传入真实 BlockEntity 保留方块 NBT。
     */
    public static void handleChainsawBlock(LevelAccessor world, double x, double y, double z, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || itemstack == null) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = serverLevel.getBlockState(pos);
        if (state.is(BlockTags.LOGS) || state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(CHAINSAW_BLOCKS_TAG)) {
            BlockEntity be = serverLevel.getBlockEntity(pos);
            Block.dropResources(state, serverLevel, pos, be);
            serverLevel.destroyBlock(pos, false);
            if (itemstack.hurt(1, serverLevel.getRandom(), null)) {
                itemstack.shrink(1);
                itemstack.setDamageValue(0);
            }
        }
        SoundEvent sawSound = ApocalypsenowModSounds.CHAINSAW_NEW.get();
        if (sawSound != null) {
            serverLevel.playSound(null, pos, sawSound, SoundSource.PLAYERS, 0.6F, 1.0F);
        }
        serverLevel.sendParticles(ApocalypsenowModParticleTypes.SMOKE_1.get(), x + 0.5D, y + 0.5D, z + 0.5D, 2, 0.1D, 0.2D, 0.1D, 0.05D);
    }

    /**
     * 防毒面具刻逻辑修复：仅服务端执行，先判 hasEffect(POISON) 再移除以根治每秒 40 次事件风暴，GASMASKEFFECT 剩余低于 40 刻再续期。
     */
    public static void handleGasmaskTick(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        if (!isModConfigTrue(ApocalypsenowconfigurationConfiguration.AMORS_HAVE_EFFECT, true)) {
            return;
        }
        if (living.hasEffect(MobEffects.POISON)) {
            living.removeEffect(MobEffects.POISON);
        }
        addThrottledEffectDirect(living, ApocalypsenowModMobEffects.GASMASKEFFECT.get(), 80, 1, 40);
    }

    /**
     * 通用装备刻效果节流转发器：统一拦截全部高频装备 tick 过程的每刻 addEffect 同步风暴。
     */
    public static boolean addThrottledArmorEffect(LivingEntity entity, MobEffectInstance instance) {
        if (entity == null || instance == null) {
            return false;
        }
        if (!ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            return entity.addEffect(instance);
        }
        if (entity.level().isClientSide()) {
            return false;
        }
        MobEffect effect = instance.getEffect();
        int amp = instance.getAmplifier();
        int origDuration = instance.getDuration();

        int targetDuration;
        int threshold;
        if (effect == MobEffects.NIGHT_VISION) {
            targetDuration = Math.max(origDuration, 240);
            threshold = 210;
        } else if (effect == ApocalypsenowModMobEffects.PLACEHOLDEREFFECTIGNORE.get()
                || effect == ApocalypsenowModMobEffects.PLACEHOLDERCIVILIANEFFECT.get()) {
            targetDuration = Math.max(origDuration, 45);
            threshold = 25;
        } else {
            targetDuration = Math.max(origDuration, 80);
            threshold = 40;
        }

        MobEffectInstance existing = entity.getEffect(effect);
        if (existing != null && existing.getAmplifier() >= amp && existing.getDuration() >= threshold) {
            return false;
        }
        return entity.addEffect(new MobEffectInstance(effect, targetDuration, amp, instance.isAmbient(), instance.isVisible(), instance.showIcon()));
    }

    /**
     * 滑冰靴刻逻辑修复：仅服务端、每 5 刻检测一次冰面，缓存标签并节流速度效果。
     */
    public static void handleHockeyBootsTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(entity instanceof LivingEntity living) || world == null || world.isClientSide()) {
            return;
        }
        if (living.tickCount % 5 != 0) {
            return;
        }
        if (world.getBlockState(BlockPos.containing(x, y - 1.0D, z)).is(ICE_BLOCKS_TAG)) {
            addThrottledEffectDirect(living, MobEffects.MOVEMENT_SPEED, 50, 1, 30);
        }
    }

    /**
     * 指南针手持提示修复：节流至每 10 刻发送一次，且使用标准可翻译键。
     */
    public static void handleWorldCompassTick(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (player.tickCount % 10 != 0) {
            return;
        }
        Direction dir = player.getDirection();
        String literal = switch (dir) {
            case NORTH -> "North";
            case SOUTH -> "South";
            case WEST -> "West";
            case EAST -> "East";
            default -> null;
        };
        if (literal != null) {
            player.displayClientMessage(localizeMessage(literal), true);
        }
    }

    /**
     * 技能书进度颁发安全实现（根治 MCR-31 进度空指针 + 双端扣书 + 已有进度/创造误吞书）。
     */
    public static void grantBookAdvancement(Entity entity, Item bookItem, ResourceLocation advancementId) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        Advancement advancement = player.server.getAdvancements().getAdvancement(advancementId);
        if (advancement == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) {
            for (String criteria : progress.getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criteria);
            }
            if (!player.getAbilities().instabuild) {
                player.getInventory().clearOrCountMatchingItems(stack -> stack.getItem() == bookItem, 1, player.inventoryMenu.getCraftSlots());
            }
        }
    }

    /**
     * 击杀原版进度过程前置守卫：若对应进度不存在或事件非有效服务端玩家击杀，则直接跳过防止 75 处 getOrStartProgress 空指针。
     */
    public static boolean shouldSkipKillAdvancement(@Nullable Event event, Entity entity, Entity sourceentity) {
        if (entity == null || !(sourceentity instanceof ServerPlayer player)) {
            return true;
        }
        if (event != null && event.isCanceled()) {
            return true;
        }
        return player.server.getAdvancements().getAdvancement(ADV_KILL_A_MOB) == null;
    }

    /**
     * 将 96 个物品类的硬编码英文提示转为可翻译文本组件（受客户端本地化配置开关控制）。
     */
    public static MutableComponent localizeTooltip(String literal) {
        if (literal == null) {
            return Component.empty();
        }
        if (ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            String key = TOOLTIP_LITERAL_TO_KEY.get(literal);
            if (key != null) {
                return Component.translatable(key);
            }
        }
        return Component.literal(literal);
    }

    /**
     * 将过程类动作栏硬编码英文转为可翻译文本组件（受客户端本地化配置开关控制）。
     */
    public static MutableComponent localizeMessage(String literal) {
        if (literal == null) {
            return Component.empty();
        }
        if (ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            String key = MESSAGE_LITERAL_TO_KEY.get(literal);
            if (key != null) {
                return Component.translatable(key);
            }
        }
        return Component.literal(literal);
    }

    /**
     * 修复合成保留物品构造白板 new ItemStack(this) 导致附魔、自定义命名与 NBT 全部丢失且无视 Unbreakable 的缺陷（MCR-66）。
     * 原逻辑不扣耐久的 4 类物品（针、肥皂、注射器、毛巾）直接保留原栈单件副本；
     * 原逻辑扣 1 点耐久的 19 类工具仅在非 Unbreakable 时增加 1 点损耗，损耗达到或超过最大耐久时返回空栈。
     */
    public static ItemStack getPreservedCraftingRemainingItem(Item item, ItemStack itemstack) {
        if (itemstack == null || itemstack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = itemstack.copy();
        copy.setCount(1);
        boolean consumesDurability = !(item instanceof NeedleItem
                || item instanceof SoapItem
                || item instanceof SyringeItem
                || item instanceof TowelItem);
        if (consumesDurability) {
            boolean unbreakable = copy.hasTag() && copy.getTag() != null && copy.getTag().getBoolean("Unbreakable");
            if (!unbreakable) {
                int maxDamage = copy.getMaxDamage();
                if (maxDamage > 0) {
                    int nextDamage = copy.getDamageValue() + 1;
                    if (nextDamage >= maxDamage) {
                        return ItemStack.EMPTY;
                    }
                    copy.setDamageValue(nextDamage);
                }
            }
        }
        return copy;
    }

    // ==================== 内部工具方法 ====================

    private static boolean hasBandageProtection(LivingEntity living) {
        return living.hasEffect(ApocalypsenowModMobEffects.BANDAGED.get())
                || living.hasEffect(ApocalypsenowModMobEffects.BANDAGEDD.get());
    }

    private static boolean isCreativeOrSpectator(Entity entity) {
        return entity instanceof Player player && (player.isCreative() || player.isSpectator());
    }

    private static boolean isModConfigTrue(ForgeConfigSpec.ConfigValue<Boolean> value, boolean fallback) {
        if (!ApocalypsenowconfigurationConfiguration.SPEC.isLoaded()) {
            return fallback;
        }
        Boolean result = value.get();
        return result != null ? result : fallback;
    }

    private static void enqueueSafeRemoveEffect(LivingEntity living, MobEffect effect) {
        enqueueEndOfTick(() -> {
            if (living.isAlive() && !living.isRemoved() && !living.level().isClientSide() && living.hasEffect(effect)) {
                living.removeEffect(effect);
            }
        });
    }

    private static void enqueueThrottledAddEffect(LivingEntity living, MobEffect effect, int duration, int amplifier, int renewThreshold) {
        MobEffectInstance existing = living.getEffect(effect);
        if (existing != null && existing.getAmplifier() >= amplifier && existing.getDuration() >= renewThreshold) {
            return;
        }
        enqueueEndOfTick(() -> {
            if (!living.isAlive() || living.isRemoved() || living.level().isClientSide()) {
                return;
            }
            MobEffectInstance current = living.getEffect(effect);
            if (current != null && current.getAmplifier() >= amplifier && current.getDuration() >= renewThreshold) {
                return;
            }
            living.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false));
        });
    }

    private static void addThrottledEffectDirect(LivingEntity living, MobEffect effect, int duration, int amplifier, int renewThreshold) {
        MobEffectInstance existing = living.getEffect(effect);
        if (existing != null && existing.getAmplifier() >= amplifier && existing.getDuration() >= renewThreshold) {
            return;
        }
        living.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false));
    }

    private static void sendThrottledActionBar(LivingEntity living, String literal) {
        if (living instanceof Player player && player.tickCount % 40 == 0) {
            player.displayClientMessage(localizeMessage(literal), true);
        }
    }

    private static Item resolveCooldownItem(@Nullable ItemStack stack, Item fallback) {
        if (stack != null && !stack.isEmpty() && stack.getItem() != Items.AIR) {
            return stack.getItem();
        }
        return fallback;
    }

    private static void addPlayerCooldown(LivingEntity living, Item item, int ticks) {
        if (living instanceof Player player && item != null && item != Items.AIR) {
            player.getCooldowns().addCooldown(item, ticks);
        }
    }

    private static void consumeSingleItem(LivingEntity living, @Nullable ItemStack handStack, Item expectedItem) {
        if (!(living instanceof Player player) || player.getAbilities().instabuild) {
            return;
        }
        if (handStack != null && !handStack.isEmpty() && handStack.getItem() == expectedItem) {
            handStack.shrink(1);
            return;
        }
        player.getInventory().clearOrCountMatchingItems(stack -> stack.getItem() == expectedItem, 1, player.inventoryMenu.getCraftSlots());
    }
}
