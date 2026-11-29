package com.hp.apocalypsenowbugfix.test;

import com.hp.apocalypsenowbugfix.ApocalypseNowBugFixMod;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.mcreator.apocalypsenow.ApocalypsenowMod;
import net.mcreator.apocalypsenow.block.entity.BlackpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.IronsafeBlockEntity;
import net.mcreator.apocalypsenow.entity.ClimbingropewithhookProjectileEntity;
import net.mcreator.apocalypsenow.entity.CockroachEntity;
import net.mcreator.apocalypsenow.entity.Crawler1Entity;
import net.mcreator.apocalypsenow.entity.DropboxEntity;
import net.mcreator.apocalypsenow.entity.Military01Entity;
import net.mcreator.apocalypsenow.entity.Runner57Entity;
import net.mcreator.apocalypsenow.entity.SpraypeppergasEntity;
import net.mcreator.apocalypsenow.entity.Walker16Entity;
import net.mcreator.apocalypsenow.init.ApocalypsenowModBlocks;
import net.mcreator.apocalypsenow.init.ApocalypsenowModEntities;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.procedures.CoktelmolotovProcedure;
import net.mcreator.apocalypsenow.procedures.FurnitureWrenchRightclickedOnBlockProcedure;
import net.mcreator.apocalypsenow.procedures.PainKillersRightClickedInAirProcedure;
import net.mcreator.apocalypsenow.procedures.PanLivingEntityIsHitWithToolProcedure;
import net.mcreator.apocalypsenow.procedures.WalkersgameruleconditionProcedure;
import net.mcreator.apocalypsenow.world.inventory.IronsafeboxGUIMenu;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Apocalypse Now Bug Fixes 服务端全量回归与 Mixin 审计 GameTest 套件。
 */
@GameTestHolder(ApocalypseNowBugFixMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class ApocalypseNowBugFixGameTests {

    private static ServerPlayer createConnectedTestPlayer(ServerLevel level, BlockPos pos) {
        MinecraftServer server = level.getServer();
        ServerPlayer player = new ServerPlayer(server, level, new GameProfile(UUID.randomUUID(), "apoc_tester"));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        player.connection = new ServerGamePacketListenerImpl(server, connection, player);
        player.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        return player;
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void auditAllServerMixins(GameTestHelper helper) {
        MixinEnvironment.getCurrentEnvironment().audit();
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyWorkQueueSafety(GameTestHelper helper) {
        AtomicInteger counter = new AtomicInteger(0);
        // 空任务与 tick<=0 任务不能崩主循环或永久泄漏
        ApocalypsenowMod.queueServerWork(0, null);
        ApocalypsenowMod.queueServerWork(-5, counter::incrementAndGet);
        ApocalypsenowMod.queueServerWork(1, () -> {
            throw new IllegalStateException("Expected test exception for workQueue isolation");
        });
        ApocalypsenowMod.queueServerWork(2, counter::incrementAndGet);

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(counter.get() == 2, "workQueue 异常隔离与 tick<=0 钳位执行次数应为 2，实际=" + counter.get());
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyContainersLootUnpackAndPseudoBe(GameTestHelper helper) throws Exception {
        ServerLevel level = helper.getLevel();
        BlockPos safePos = helper.absolutePos(new BlockPos(2, 2, 2));
        BlockPos barrelPos = helper.absolutePos(new BlockPos(4, 2, 2));
        level.setBlock(safePos, ApocalypsenowModBlocks.SAFE.get().defaultBlockState(), 3);
        level.setBlock(barrelPos, ApocalypsenowModBlocks.BLACK_PETROL_BARREL.get().defaultBlockState(), 3);

        // 1. 验证保险箱结构战利品在玩家打开菜单时按玩家上下文解包、stillValid 距离与 MCR-61 moveItemStackTo
        BlockEntity rawSafe = level.getBlockEntity(safePos);
        helper.assertTrue(rawSafe instanceof IronsafeBlockEntity, "保险箱应生成 IronsafeBlockEntity");
        IronsafeBlockEntity safeBe = (IronsafeBlockEntity) rawSafe;
        safeBe.setLootTable(new ResourceLocation("minecraft", "chests/simple_dungeon"), 12345L);

        ServerPlayer player = createConnectedTestPlayer(level, safePos.above());
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(safePos);
        IronsafeboxGUIMenu menu = new IronsafeboxGUIMenu(1, player.getInventory(), buf);
        helper.assertTrue(menu.stillValid(player), "近距离合法保险箱菜单 stillValid 应返回 true");
        // 解包后容器应不再为空
        boolean hasLoot = false;
        for (int i = 0; i < safeBe.getContainerSize(); i++) {
            if (!safeBe.getItem(i).isEmpty()) {
                hasLoot = true;
                break;
            }
        }
        helper.assertTrue(hasLoot, "服务端玩家打开带 LootTable 的保险箱应自动解包战利品");

        // 远离后 stillValid 应返回 false
        player.setPos(safePos.getX() + 50.0D, safePos.getY(), safePos.getZ() + 50.0D);
        helper.assertTrue(!menu.stillValid(player), "远离 50 格后保险箱 stillValid 应返回 false");

        // 校验 MCR-61：moveItemStackTo 对空槽与合并槽传入 incomingStack 而非槽内空栈/旧栈
        SimpleContainer probeInv = new SimpleContainer(2);
        probeInv.setItem(1, new ItemStack(Items.COAL, 2));
        final boolean[] sawEmptyInMayPlace = {false};
        final boolean[] blockedIncoming = {false};
        Slot emptySlot = new Slot(probeInv, 0, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (stack.isEmpty()) {
                    sawEmptyInMayPlace[0] = true;
                }
                return false;
            }
        };
        Slot rejectIncomingSlot = new Slot(probeInv, 1, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (stack.getCount() == 3) {
                    blockedIncoming[0] = true;
                    return false;
                }
                return true;
            }
        };
        menu.slots.set(0, emptySlot);
        menu.slots.set(1, rejectIncomingSlot);
        Method moveMethod = IronsafeboxGUIMenu.class.getDeclaredMethod("moveItemStackTo", ItemStack.class, int.class, int.class, boolean.class);
        moveMethod.setAccessible(true);
        ItemStack incoming = new ItemStack(Items.COAL, 3);
        moveMethod.invoke(menu, incoming, 0, 2, false);
        helper.assertTrue(!sawEmptyInMayPlace[0], "MCR-61: 空槽不应收到 ItemStack.EMPTY");
        helper.assertTrue(blockedIncoming[0] && incoming.getCount() == 3, "MCR-61: 合并槽应将 incomingStack 传入 mayPlace 并拒绝合并");

        // 2. 验证伪容器彩色油桶禁止漏斗吞物且流体能力已缓存
        BlockEntity rawBarrel = level.getBlockEntity(barrelPos);
        helper.assertTrue(rawBarrel instanceof BlackpetrolbarrelBlockEntity, "黑色油桶应生成 BlackpetrolbarrelBlockEntity");
        BlackpetrolbarrelBlockEntity barrelBe = (BlackpetrolbarrelBlockEntity) rawBarrel;
        helper.assertTrue(barrelBe.getSlotsForFace(Direction.UP).length == 0, "伪容器彩色油桶应返回空槽位数组防漏斗吞物");
        helper.assertTrue(!barrelBe.canPlaceItemThroughFace(0, new ItemStack(Items.DIAMOND), Direction.UP), "伪容器彩色油桶不应允许漏斗塞入物品");
        helper.assertTrue(!barrelBe.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).isPresent(), "伪容器彩色油桶不应暴露 ITEM_HANDLER");
        var fluidCap1 = barrelBe.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP);
        var fluidCap2 = barrelBe.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP);
        helper.assertTrue(fluidCap1.isPresent() && fluidCap1 == fluidCap2, "油桶 FLUID_HANDLER LazyOptional 应被缓存复用");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyBlocksMapColorsLightingAndTicks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos concretePos = helper.absolutePos(new BlockPos(2, 2, 2));
        BlockPos windowPos = helper.absolutePos(new BlockPos(3, 2, 2));
        BlockPos paperPos = helper.absolutePos(new BlockPos(4, 2, 2));
        BlockPos barrelPos = helper.absolutePos(new BlockPos(5, 2, 2));

        BlockState concreteState = ApocalypsenowModBlocks.CONCRETE_BRICKS.get().defaultBlockState();
        BlockState windowState = ApocalypsenowModBlocks.IRON_WINDOW.get().defaultBlockState();
        BlockState paperState = ApocalypsenowModBlocks.PAPERTRASH.get().defaultBlockState();
        BlockState barrelState = ApocalypsenowModBlocks.PETROL_BARREL.get().defaultBlockState();

        level.setBlock(concretePos, concreteState, 3);
        level.setBlock(windowPos, windowState, 3);
        level.setBlock(paperPos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(paperPos, paperState, 3);
        level.setBlock(barrelPos, barrelState, 3);

        // MCR-07 地图色校验
        helper.assertTrue(concreteState.getMapColor(level, concretePos) != MapColor.NONE, "混凝土砖 MapColor 不应为 NONE");
        helper.assertTrue(windowState.getMapColor(level, windowPos) != MapColor.NONE, "铁窗 MapColor 不应为 NONE");
        helper.assertTrue(barrelState.getMapColor(level, barrelPos) != MapColor.NONE, "油桶 MapColor 不应为 NONE");

        // MCR-09 实心立方体遮光与铁窗不遮挡校验
        helper.assertTrue(concreteState.getLightBlock(level, concretePos) == level.getMaxLightLevel(), "混凝土砖应完整遮挡光照 (15)");
        helper.assertTrue(!concreteState.propagatesSkylightDown(level, concretePos), "混凝土砖不应透射天光");
        helper.assertTrue(!windowState.canOcclude(), "IronBarsBlock 铁窗应开启 noOcclusion 防 X-Ray 透视缝");

        // MCR-10 纸垃圾不再每 1 tick 永久自调度；油桶实现 isFireSource
        helper.assertTrue(!level.getBlockTicks().hasScheduledTick(paperPos, paperState.getBlock()), "纸垃圾不应挂入 1t 永久自调度");
        helper.assertTrue(barrelState.isFireSource(level, barrelPos, Direction.UP), "油桶顶面应通过 isFireSource 支持长燃");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyEntitiesTrackingSpawningAndAi(GameTestHelper helper) throws Exception {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));

        // MCR-14 追踪半径、分类与 MobType
        helper.assertTrue(ApocalypsenowModEntities.RUNNER_57.get().clientTrackingRange() <= 8, "Runner57 追踪半径应收敛 <= 8，实际=" + ApocalypsenowModEntities.RUNNER_57.get().clientTrackingRange());
        helper.assertTrue(ApocalypsenowModEntities.DROPBOX.get().clientTrackingRange() <= 10, "Dropbox 追踪半径应收敛 <= 10");
        helper.assertTrue(ApocalypsenowModEntities.CLIMBINGROPEWITHHOOK_PROJECTILE.get().clientTrackingRange() <= 4, "投射物追踪半径应收敛 <= 4");
        helper.assertTrue(ApocalypsenowModEntities.LOOTER_1.get().getCategory() == MobCategory.MONSTER, "LOOTER_1 应修正为 MobCategory.MONSTER");

        Crawler1Entity crawler = ApocalypsenowModEntities.CRAWLER_1.get().create(level);
        Walker16Entity walker16 = ApocalypsenowModEntities.WALKER_16.get().create(level);
        Runner57Entity runner57 = ApocalypsenowModEntities.RUNNER_57.get().create(level);
        CockroachEntity cockroach = ApocalypsenowModEntities.COCKROACH.get().create(level);
        helper.assertTrue(crawler != null && crawler.getMobType() == MobType.UNDEAD, "Crawler1 应为 UNDEAD");
        helper.assertTrue(walker16 != null && walker16.getMobType() == MobType.UNDEAD, "Walker16 应为 UNDEAD");
        helper.assertTrue(runner57 != null && runner57.getMobType() == MobType.UNDEAD, "Runner57 应为 UNDEAD");
        helper.assertTrue(cockroach != null && cockroach.getMobType() == MobType.ARTHROPOD, "Cockroach 应为 ARTHROPOD");

        // MCR-15 僵尸火把照明区禁止刷怪校验（在放了火把的位置返回 false）
        level.setBlock(pos, Blocks.TORCH.defaultBlockState(), 3);
        BlockPos litAir = pos.east();
        level.setBlock(litAir, Blocks.AIR.defaultBlockState(), 3);
        helper.assertTrue(!WalkersgameruleconditionProcedure.execute(level, litAir.getX(), litAir.getY(), litAir.getZ()),
                "火把照明格应被 WalkersgameruleconditionProcedure 拒绝刷怪");

        // MCR-17 友军军人补齐近战攻击与反击 AI；空投箱和平不消失
        Military01Entity military = ApocalypsenowModEntities.MILITARY_01.get().create(level);
        helper.assertTrue(military != null, "应能创建 Military01Entity");
        boolean hasMelee = military.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof MeleeAttackGoal);
        boolean hasHurtBy = military.targetSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof HurtByTargetGoal);
        helper.assertTrue(hasMelee && hasHurtBy, "友军军人 Military01 应补齐 MeleeAttackGoal 与 HurtByTargetGoal");

        DropboxEntity dropbox = ApocalypsenowModEntities.DROPBOX.get().create(level);
        helper.assertTrue(dropbox != null, "应能创建 DropboxEntity");
        Method despawnMethod = net.minecraft.world.entity.Mob.class.getDeclaredMethod("shouldDespawnInPeaceful");
        despawnMethod.setAccessible(true);
        helper.assertTrue(!((Boolean) despawnMethod.invoke(dropbox)), "空投箱在和平模式不应自动消失");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyProjectilesAntiDupeAndMolotovSafety(GameTestHelper helper) throws Exception {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));

        // MCR-18 投射物 getPickupItem 返回独立副本，修改不污染 PROJECTILE_ITEM 单例
        ClimbingropewithhookProjectileEntity rope = new ClimbingropewithhookProjectileEntity(
                ApocalypsenowModEntities.CLIMBINGROPEWITHHOOK_PROJECTILE.get(), pos.getX(), pos.getY() + 2, pos.getZ(), level);
        Method ropePickup = ClimbingropewithhookProjectileEntity.class.getDeclaredMethod("getPickupItem");
        ropePickup.setAccessible(true);
        ItemStack pickup1 = (ItemStack) ropePickup.invoke(rope);
        pickup1.setCount(0);
        ItemStack pickup2 = (ItemStack) ropePickup.invoke(rope);
        helper.assertTrue(!pickup2.isEmpty() && !ClimbingropewithhookProjectileEntity.PROJECTILE_ITEM.isEmpty(),
                "MCR-18: 清空拾取副本绝不能污染静态单例 PROJECTILE_ITEM");

        // MCR-18 胡椒喷雾返回独立副本
        SpraypeppergasEntity gas = new SpraypeppergasEntity(
                ApocalypsenowModEntities.SPRAYPEPPERGAS.get(), pos.getX(), pos.getY() + 2, pos.getZ(), level);
        Method gasPickup = SpraypeppergasEntity.class.getDeclaredMethod("getPickupItem");
        gasPickup.setAccessible(true);
        helper.assertTrue(!((ItemStack) gasPickup.invoke(gas)).isEmpty(), "胡椒喷雾应返回有效副本");

        // MCR-33 燃烧瓶不覆写基岩且不按 x*3 写错远坐标
        BlockPos bedrockPos = pos.offset(3, 1, 0);
        level.setBlock(bedrockPos, Blocks.BEDROCK.defaultBlockState(), 3);
        CoktelmolotovProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(level.getBlockState(bedrockPos).is(Blocks.BEDROCK), "燃烧瓶放火绝不能破坏/覆写基岩方块");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 120)
    public static void verifyPotionCmeMedicalAndPainKillers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
        ServerPlayer player = createConnectedTestPlayer(level, pos);
        player.setHealth(10.0F);

        // 1. 止痛药应回复 +3 血（10 -> 13），而非误写 getMaxHealth()+3 瞬间回满血
        ItemStack painkiller = new ItemStack(ApocalypsenowModItems.PAIN_KILLERS.get(), 1);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, painkiller);
        PainKillersRightClickedInAirProcedure.execute(player, painkiller);
        helper.assertTrue(player.getHealth() >= 12.5F && player.getHealth() <= 13.5F,
                "止痛药应回复 3 点生命 (10 -> 13)，实际=" + player.getHealth());

        // 2. MCR-55 + MCR-25 压力测试：同时挂载 SCRATCH / ZOMBIFICATION / GPNV / WALKING / ONGUARD 并调用 removeAllEffects()
        Zombie subject = EntityType.ZOMBIE.create(level);
        helper.assertTrue(subject != null, "应能创建测试僵尸");
        subject.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        level.addFreshEntity(subject);
        float hpBefore = subject.getHealth();
        subject.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.SCRATCH.get(), 200, 0));
        subject.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ZOMBIFICATION.get(), 200, 0));
        subject.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.GPNVEFFECT.get(), 200, 0));
        subject.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.WALKING.get(), 200, 0));
        subject.addEffect(new MobEffectInstance(ApocalypsenowModMobEffects.ONGUARD.get(), 200, 0));

        // 触发一次 tickEffects + removeAllEffects（模拟牛奶 / /effect clear），验证 0 CME、0 误杀、0 反向感染
        subject.tick();
        subject.removeAllEffects();
        helper.assertTrue(subject.isAlive() && subject.getHealth() >= hpBefore - 2.0F,
                "净化/removeAllEffects 绝不能触发 Zombification 100F 秒杀");
        helper.assertTrue(!subject.hasEffect(ApocalypsenowModMobEffects.INFECTION.get()),
                "净化抓伤绝不能反向触发 INFECTION 或 CME");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyFurnitureWrenchAntiDupePanAndFood(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shelfPos = helper.absolutePos(new BlockPos(3, 2, 3));
        level.setBlock(shelfPos, ApocalypsenowModBlocks.METAL_SHELVES.get().defaultBlockState(), 3);
        BlockEntity be = level.getBlockEntity(shelfPos);
        helper.assertTrue(be instanceof Container, "金属货架应生成 Container 方块实体");
        ((Container) be).setItem(0, new ItemStack(Items.DIAMOND, 1));

        // 使用家具扳手切换金属货架，统计新货架 + 地面掉落物的钻石总数必须严格等于 1（零刷物！）
        ServerPlayer wrenchPlayer = createConnectedTestPlayer(level, shelfPos.above());
        FurnitureWrenchRightclickedOnBlockProcedure.execute(level, shelfPos.getX(), shelfPos.getY(), shelfPos.getZ(), wrenchPlayer);
        int totalDiamonds = 0;
        BlockEntity newBe = level.getBlockEntity(shelfPos);
        if (newBe instanceof Container container) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack s = container.getItem(i);
                if (s.is(Items.DIAMOND)) {
                    totalDiamonds += s.getCount();
                }
            }
        }
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(shelfPos).inflate(3.0D));
        for (ItemEntity drop : drops) {
            if (drop.getItem().is(Items.DIAMOND)) {
                totalDiamonds += drop.getItem().getCount();
            }
        }
        helper.assertTrue(totalDiamonds == 1, "家具扳手切换货架后钻石总数必须严格为 1（禁止刷物），实际=" + totalDiamonds);

        // 平底锅攻击不因缺失 apocalypsenow:panhitting 音效抛 NPE 崩溃
        PanLivingEntityIsHitWithToolProcedure.execute(level, shelfPos.getX(), shelfPos.getY(), shelfPos.getZ());

        // 熟泡面可正常食用
        ItemStack cookedNoodles = new ItemStack(ApocalypsenowModItems.COOKEDNOODLES.get());
        helper.assertTrue(cookedNoodles.getUseAnimation() == UseAnim.EAT, "熟泡面应为 UseAnim.EAT");
        helper.assertTrue(cookedNoodles.getUseDuration() == 32, "熟泡面食用时长应为 32，实际=" + cookedNoodles.getUseDuration());

        // MCR-62 抽检 0 挖速物品恢复为 1.0F
        ItemStack cannedWater = new ItemStack(ApocalypsenowModItems.CANNED_WATER.get());
        ItemStack appleJuice = new ItemStack(ApocalypsenowModItems.APPLEJUICEBOX.get());
        helper.assertTrue(cannedWater.getDestroySpeed(Blocks.DIRT.defaultBlockState()) == 1.0F, "罐装水挖速应为 1.0F");
        helper.assertTrue(appleJuice.getDestroySpeed(Blocks.DIRT.defaultBlockState()) == 1.0F, "苹果汁盒挖速应为 1.0F");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyDatapacksRecipesTagsAndAdvancements(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        RecipeManager recipes = server.getRecipeManager();

        // 1. 篝火烤罐头豆产出应为 cooked_canned_beans 而非 cooked_canned_pork
        Optional<? extends Recipe<?>> beansCamp = recipes.byKey(new ResourceLocation("apocalypsenow", "cookedbeenscamp"));
        helper.assertTrue(beansCamp.isPresent(), "cookedbeenscamp 配方应存在");
        ItemStack beansOut = beansCamp.get().getResultItem(server.registryAccess());
        helper.assertTrue(beansOut.getItem().builtInRegistryHolder().key().location().getPath().equals("cooked_canned_beans"),
                "cookedbeenscamp 产物应为 cooked_canned_beans，实际=" + beansOut.getItem());

        // 2. 10 个旧 1.19 smithing 与废弃 rockeyhelmetrecipe 应被干净跳过（无加载报错）
        helper.assertTrue(recipes.byKey(new ResourceLocation("apocalypsenow", "combataxe")).isEmpty(), "旧版 smithing combataxe 应被条件禁用");
        helper.assertTrue(recipes.byKey(new ResourceLocation("apocalypsenow", "rockeyhelmetrecipe")).isEmpty(), "损坏的 rockeyhelmetrecipe 应被条件禁用");
        helper.assertTrue(recipes.byKey(new ResourceLocation("apocalypsenow", "flamecombataxerecipe")).isPresent(), "修复后的 flamecombataxerecipe 应正常加载");

        // 3. cloth 标签不再因缺失 nurse_helmet 被整表丢弃
        var clothTag = ItemTags.create(new ResourceLocation("apocalypsenow", "armor/cloth"));
        helper.assertTrue(server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ITEM).getTag(clothTag).isPresent(),
                "apocalypsenow:armor/cloth 标签应成功加载");

        // 4. 4 个进度与 4 个陷阱战利品表正常加载且无 deleted_mod_element
        Advancement propAdv = server.getAdvancements().getAdvancement(new ResourceLocation("apocalypsenow", "property_brothers"));
        helper.assertTrue(propAdv != null, "property_brothers 进度应正常加载");
        LootTable landMineLoot = server.getLootData().getLootTable(new ResourceLocation("apocalypsenow", "blocks/land_mine"));
        helper.assertTrue(landMineLoot != LootTable.EMPTY, "land_mine 战利品表不应为空");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyToolHurtEnemyDurabilityAndRattItem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
        ServerPlayer attacker = createConnectedTestPlayer(level, pos);
        Zombie victim = EntityType.ZOMBIE.create(level);
        helper.assertTrue(victim != null, "应能创建受害僵尸");
        victim.setPos(pos.getX() + 1.0D, pos.getY(), pos.getZ());
        level.addFreshEntity(victim);

        // MCR-23 工具 hurtEnemy 扣攻击者耐久而不是受害者耐久
        ItemStack chainsaw = new ItemStack(ApocalypsenowModItems.CHAINSAW.get());
        int dmgBefore = chainsaw.getDamageValue();
        chainsaw.getItem().hurtEnemy(chainsaw, victim, attacker);
        helper.assertTrue(chainsaw.getDamageValue() > dmgBefore, "电锯 hurtEnemy 应正常扣除攻击者手中工具耐久");

        // 生老鼠半吃松手不应触发中毒
        ItemStack rawRat = new ItemStack(ApocalypsenowModItems.DEAD_RAT.get());
        rawRat.getItem().releaseUsing(rawRat, level, attacker, 10);
        helper.assertTrue(!attacker.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "生老鼠半吃松手不应触发中毒");

        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void verifyCraftingRemainingItemPreserveMcr66(GameTestHelper helper) {
        // 1. 全部 19 个原逻辑扣 1 点耐久的合成保留物品：保留附魔/自定义命名/NBT、正常扣 1 耐久、满损返空、Unbreakable 不扣耐久且不损坏
        List<RegistryObject<Item>> damagedItems = List.of(
                ApocalypsenowModItems.BALLPEEN_HAMMER,
                ApocalypsenowModItems.CAN_OPENER,
                ApocalypsenowModItems.CLEANBUCKET,
                ApocalypsenowModItems.DRILL,
                ApocalypsenowModItems.FERTILIZER,
                ApocalypsenowModItems.GARDENING_SAW,
                ApocalypsenowModItems.GARDENING_SCISSORS,
                ApocalypsenowModItems.HAMMER,
                ApocalypsenowModItems.PREMIUM_HAMMER,
                ApocalypsenowModItems.IMPROVISED_HAMMER,
                ApocalypsenowModItems.MEAT_HAMMER,
                ApocalypsenowModItems.RUBBER_HAMMER,
                ApocalypsenowModItems.SAW,
                ApocalypsenowModItems.SCISSORS,
                ApocalypsenowModItems.SCISSORST,
                ApocalypsenowModItems.SCREWDRIVER,
                ApocalypsenowModItems.SLEDGE_HAMMER,
                ApocalypsenowModItems.SLEDGEHAMMERR,
                ApocalypsenowModItems.WOODEN_HAMMER
        );
        helper.assertTrue(damagedItems.size() == 19, "扣耐久类合成保留物品应为 19 个");

        for (RegistryObject<Item> itemObj : damagedItems) {
            Item item = itemObj.get();
            String id = itemObj.getId().toString();

            // 1.1 普通损耗 + 保留附魔/改名/自定义 NBT
            ItemStack normal = new ItemStack(item);
            normal.enchant(Enchantments.UNBREAKING, 3);
            normal.setHoverName(Component.literal("定制工具_" + id));
            normal.getOrCreateTag().putString("Mcr66Tag", "preserved");
            ItemStack rem = normal.getCraftingRemainingItem();
            helper.assertTrue(!rem.isEmpty() && rem != normal, "MCR-66: " + id + " 应返回非空独立副本");
            helper.assertTrue(rem.is(item) && rem.getCount() == 1, "MCR-66: " + id + " 返回件数必须为 1");
            helper.assertTrue(rem.getDamageValue() == 1, "MCR-66: " + id + " 应扣 1 点耐久，实际=" + rem.getDamageValue());
            helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, rem) == 3,
                    "MCR-66: " + id + " 合成后丢失了附魔");
            helper.assertTrue(rem.hasCustomHoverName() && rem.getHoverName().getString().equals("定制工具_" + id),
                    "MCR-66: " + id + " 合成后丢失了自定义命名");
            helper.assertTrue(rem.hasTag() && "preserved".equals(rem.getTag().getString("Mcr66Tag")),
                    "MCR-66: " + id + " 合成后丢失了自定义 NBT");

            // 1.2 最后 1 点耐久耗尽应返回 ItemStack.EMPTY
            ItemStack breaking = new ItemStack(item);
            int maxDmg = breaking.getMaxDamage();
            helper.assertTrue(maxDmg > 0, "MCR-66: " + id + " 最大耐久应大于 0");
            breaking.setDamageValue(maxDmg - 1);
            helper.assertTrue(breaking.getCraftingRemainingItem().isEmpty(),
                    "MCR-66: " + id + " 最后 1 点耐久合成后应返回 ItemStack.EMPTY");

            // 1.3 挂载 Unbreakable 时不扣耐久也不损坏，并完整保留附魔/改名/NBT
            ItemStack unbreakable = new ItemStack(item);
            unbreakable.enchant(Enchantments.MENDING, 1);
            unbreakable.setHoverName(Component.literal("不毁_" + id));
            unbreakable.getOrCreateTag().putBoolean("Unbreakable", true);
            unbreakable.getOrCreateTag().putInt("CustomMarker", 42);
            unbreakable.setDamageValue(maxDmg - 1);
            ItemStack unbRem = unbreakable.getCraftingRemainingItem();
            helper.assertTrue(!unbRem.isEmpty(), "MCR-66: Unbreakable " + id + " 不应损坏为空");
            helper.assertTrue(unbRem.getDamageValue() == maxDmg - 1,
                    "MCR-66: Unbreakable " + id + " 不应扣除耐久，实际=" + unbRem.getDamageValue());
            helper.assertTrue(unbRem.hasTag() && unbRem.getTag().getBoolean("Unbreakable")
                    && unbRem.getTag().getInt("CustomMarker") == 42,
                    "MCR-66: Unbreakable " + id + " 丢失了 Unbreakable 或自定义 NBT");
            helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MENDING, unbRem) == 1,
                    "MCR-66: Unbreakable " + id + " 丢失了附魔");
        }

        // 2. 全部 4 个原逻辑不扣耐久的合成保留物品：保留附魔/改名/NBT、单件返回（防堆叠刷物）、不扣耐久（含带耐久上限的 Towel）
        List<RegistryObject<Item>> undamagedItems = List.of(
                ApocalypsenowModItems.NEEDLE,
                ApocalypsenowModItems.SOAP,
                ApocalypsenowModItems.SYRINGE,
                ApocalypsenowModItems.TOWEL
        );
        helper.assertTrue(undamagedItems.size() == 4, "不扣耐久类合成保留物品应为 4 个");

        for (RegistryObject<Item> itemObj : undamagedItems) {
            Item item = itemObj.get();
            String id = itemObj.getId().toString();
            int stackCount = item.getMaxStackSize() > 1 ? 3 : 1;
            ItemStack stack = new ItemStack(item, stackCount);
            stack.enchant(Enchantments.UNBREAKING, 2);
            stack.setHoverName(Component.literal("定制保留_" + id));
            stack.getOrCreateTag().putString("Mcr66Tag", "kept");
            if (stack.getMaxDamage() > 0) {
                stack.setDamageValue(5);
            }
            ItemStack rem = stack.getCraftingRemainingItem();
            helper.assertTrue(!rem.isEmpty() && rem != stack, "MCR-66: " + id + " 应返回非空独立副本");
            helper.assertTrue(rem.is(item) && rem.getCount() == 1,
                    "MCR-66: " + id + " 即使原栈堆叠=" + stackCount + "，返还件数也必须严格为 1");
            helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, rem) == 2,
                    "MCR-66: " + id + " 合成后丢失了附魔");
            helper.assertTrue(rem.hasCustomHoverName() && rem.getHoverName().getString().equals("定制保留_" + id),
                    "MCR-66: " + id + " 合成后丢失了自定义命名");
            helper.assertTrue(rem.hasTag() && "kept".equals(rem.getTag().getString("Mcr66Tag")),
                    "MCR-66: " + id + " 合成后丢失了自定义 NBT");
            if (stack.getMaxDamage() > 0) {
                helper.assertTrue(rem.getDamageValue() == 5,
                        "MCR-66: " + id + " 原逻辑不扣耐久，耐久损耗应保持为 5，实际=" + rem.getDamageValue());
            }
        }

        helper.succeed();
    }
}
