package com.hp.apocalypsenowbugfix.helper;

import com.hp.apocalypsenowbugfix.ApocalypseNowBugFixMod;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.ApocalypsenowMod;
import net.mcreator.apocalypsenow.network.NigthvisionkeybindMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Apocalypse Now 核心修复、网络并发、容器菜单与方块实体公共辅助类。
 * 所有跨 Mixin 复用的状态、缓存与校验逻辑统一收敛至此，避免在 mixin 包内声明被内部类引用的静态成员。
 */
public final class ApocCoreHelper {
    /**
     * 网络消息注册互斥锁，防止并发阶段对 ApocalypsenowMod.messageID 的非原子自增冲突。
     */
    public static final Object NETWORK_REGISTER_LOCK = new Object();

    /**
     * 共享空槽位数组，供伪容器与零槽容器直接复用，避免无意义堆分配。
     */
    public static final int[] EMPTY_SLOTS = new int[0];

    /**
     * 容器最大有效交互距离的平方（8 格）。
     */
    private static final double MAX_CONTAINER_DISTANCE_SQR = 64.0D;

    /**
     * 夜视按键服务端最小触发间隔（单位：游戏刻），防止高频刷包。
     */
    private static final long NIGHT_VISION_COOLDOWN_TICKS = 5L;

    /**
     * 延迟工作队列停服清理回调登记标记。
     */
    private static final AtomicBoolean WORK_QUEUE_HOOK_REGISTERED = new AtomicBoolean(false);

    /**
     * 夜视按键冷却表停服清理回调登记标记。
     */
    private static final AtomicBoolean NIGHT_VISION_HOOK_REGISTERED = new AtomicBoolean(false);

    /**
     * Curios 渲染器注册移入主线程队列时的重入守卫，防止递归死循环。
     */
    private static final ThreadLocal<Boolean> CURIOS_SETUP_IN_ENQUEUED_WORK =
            ThreadLocal.withInitial(() -> Boolean.FALSE);

    /**
     * 玩家最近一次触发夜视切换按键的服务端游戏刻记录表。
     */
    private static final ConcurrentHashMap<UUID, Long> NIGHT_VISION_LAST_TICK = new ConcurrentHashMap<>();

    /**
     * 按容器槽位数缓存的连续槽位索引数组，替代每次调用 IntStream.range().toArray()。
     */
    private static final ConcurrentHashMap<Integer, int[]> CACHED_SLOTS_BY_SIZE = new ConcurrentHashMap<>();

    /**
     * 方块实体类型到容器本地化翻译键的缓存表。
     */
    private static final ConcurrentHashMap<BlockEntityType<?>, String> CONTAINER_LANG_KEY_CACHE =
            new ConcurrentHashMap<>();

    private ApocCoreHelper() {
    }

    /**
     * 标记具备额外物品能力数组需要随 invalidateCaps 释放的方块实体。
     */
    public interface ManagedCapHolder {
        void apocbugfix$invalidateExtraCaps();
    }

    /**
     * 标记具备缓存流体能力需要随 invalidateCaps 释放的油桶方块实体。
     */
    public interface ManagedFluidCapHolder {
        void apocbugfix$invalidateFluidCap();
    }

    /**
     * 标记不向玩家提供物品界面的伪容器方块实体，用于统一阻断漏斗与物流管道交互。
     */
    public interface PseudoContainerMarker {
    }

    /**
     * 安全入队服务端延迟任务：拦截空任务、将非正延迟钳位为 1 刻，并登记停服清空钩子。
     */
    public static void queueServerWorkSafe(
            Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue,
            int tick,
            Runnable action
    ) {
        if (workQueue == null || action == null) {
            return;
        }
        if (Thread.currentThread().getThreadGroup() != SidedThreadGroups.SERVER) {
            return;
        }
        ensureWorkQueueStopHook(workQueue);
        int safeTick = tick <= 0 ? 1 : tick;
        workQueue.add(new AbstractMap.SimpleEntry<>(action, safeTick));
    }

    /**
     * 安全驱动服务端延迟任务队列：以线性遍历移除到期条目并隔离单任务异常。
     */
    public static void tickServerWorkQueueSafe(
            Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue,
            TickEvent.ServerTickEvent event
    ) {
        if (event == null || event.phase != TickEvent.Phase.END || workQueue == null) {
            return;
        }
        ensureWorkQueueStopHook(workQueue);
        if (workQueue.isEmpty()) {
            return;
        }
        List<Runnable> dueActions = null;
        Iterator<AbstractMap.SimpleEntry<Runnable, Integer>> iterator = workQueue.iterator();
        while (iterator.hasNext()) {
            AbstractMap.SimpleEntry<Runnable, Integer> entry = iterator.next();
            if (entry == null || entry.getKey() == null) {
                iterator.remove();
                continue;
            }
            Integer remaining = entry.getValue();
            int nextTick = remaining == null ? 0 : remaining - 1;
            if (nextTick <= 0) {
                iterator.remove();
                if (dueActions == null) {
                    dueActions = new ArrayList<>();
                }
                dueActions.add(entry.getKey());
            } else {
                entry.setValue(nextTick);
            }
        }
        if (dueActions != null) {
            for (Runnable runnable : dueActions) {
                try {
                    runnable.run();
                } catch (Throwable throwable) {
                    ApocalypseNowBugFixMod.LOGGER.error(
                            "Error executing Apocalypse Now queued server work", throwable);
                }
            }
        }
    }

    private static void ensureWorkQueueStopHook(
            Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue
    ) {
        if (WORK_QUEUE_HOOK_REGISTERED.compareAndSet(false, true)) {
            ApocalypseNowBugFixMod.registerServerStopHook(workQueue::clear);
        }
    }

    /**
     * 将客户端 Curios 渲染器注册逻辑延迟至主线程串行队列，利用线程局部标志防止重入死循环。
     *
     * @return 返回 true 表示已接管并投递至主线程队列，调用方应取消本次并发执行；返回 false 表示正在主线程队列内放行原方法。
     */
    public static boolean beginCuriosSetupDefer(FMLClientSetupEvent event, Runnable originalCall) {
        if (Boolean.TRUE.equals(CURIOS_SETUP_IN_ENQUEUED_WORK.get())) {
            return false;
        }
        if (event == null || originalCall == null) {
            return true;
        }
        event.enqueueWork(() -> {
            CURIOS_SETUP_IN_ENQUEUED_WORK.set(Boolean.TRUE);
            try {
                originalCall.run();
            } finally {
                CURIOS_SETUP_IN_ENQUEUED_WORK.remove();
            }
        });
        return true;
    }

    /**
     * 将夜视按键网络消息注册投递至 FML 通用初始化串行工作队列，避免并发写通道映射。
     */
    public static void enqueueNightVisionMessageRegister(FMLCommonSetupEvent event) {
        if (event == null) {
            return;
        }
        event.enqueueWork(() -> ApocalypsenowMod.addNetworkMessage(
                NigthvisionkeybindMessage.class,
                NigthvisionkeybindMessage::buffer,
                NigthvisionkeybindMessage::new,
                NigthvisionkeybindMessage::handler
        ));
    }

    /**
     * 尝试为服务端玩家消耗一次夜视按键冷却，间隔不足 5 刻时拦截。
     */
    public static boolean tryConsumeNightVisionToggleCooldown(ServerPlayer player) {
        if (player == null || player.level() == null) {
            return false;
        }
        if (NIGHT_VISION_HOOK_REGISTERED.compareAndSet(false, true)) {
            ApocalypseNowBugFixMod.registerServerStopHook(NIGHT_VISION_LAST_TICK::clear);
        }
        long now = player.level().getGameTime();
        UUID uuid = player.getUUID();
        Long previous = NIGHT_VISION_LAST_TICK.get(uuid);
        if (previous != null && now >= previous && (now - previous) < NIGHT_VISION_COOLDOWN_TICKS) {
            return false;
        }
        NIGHT_VISION_LAST_TICK.put(uuid, now);
        if (NIGHT_VISION_LAST_TICK.size() > 512) {
            long expireBefore = now - 6000L;
            for (Map.Entry<UUID, Long> entry : NIGHT_VISION_LAST_TICK.entrySet()) {
                Long lastTick = entry.getValue();
                if (lastTick == null || lastTick < expireBefore) {
                    NIGHT_VISION_LAST_TICK.remove(entry.getKey(), lastTick);
                }
            }
        }
        return true;
    }

    /**
     * 校验容器菜单是否仍然合法：必须已绑定真实目标，且方块实体/实体满足存活、同维度与 8 格距离限制。
     */
    public static boolean isMenuStillValid(
            Player player,
            boolean bound,
            Supplier<Boolean> boundItemMatcher,
            BlockEntity boundBlockEntity,
            Entity boundEntity,
            ContainerLevelAccess access
    ) {
        if (player == null || !player.isAlive() || !bound) {
            return false;
        }
        if (boundItemMatcher != null) {
            return Boolean.TRUE.equals(boundItemMatcher.get());
        }
        if (boundBlockEntity != null) {
            if (boundBlockEntity.isRemoved()) {
                return false;
            }
            Level beLevel = boundBlockEntity.getLevel();
            if (beLevel == null || beLevel != player.level()) {
                return false;
            }
            BlockPos pos = boundBlockEntity.getBlockPos();
            if (beLevel.getBlockEntity(pos) != boundBlockEntity) {
                return false;
            }
            double distSqr = player.distanceToSqr(
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D
            );
            if (distSqr > MAX_CONTAINER_DISTANCE_SQR) {
                return false;
            }
            if (access != null && access != ContainerLevelAccess.NULL) {
                return access.evaluate((lvl, accessPos) ->
                                lvl == player.level()
                                        && lvl.getBlockState(accessPos).is(boundBlockEntity.getBlockState().getBlock())
                                        && player.distanceToSqr(accessPos.getX() + 0.5D, accessPos.getY() + 0.5D, accessPos.getZ() + 0.5D) <= MAX_CONTAINER_DISTANCE_SQR,
                        false);
            }
            return true;
        }
        if (boundEntity != null) {
            return boundEntity.isAlive()
                    && !boundEntity.isRemoved()
                    && boundEntity.level() == player.level()
                    && player.distanceToSqr(boundEntity) <= MAX_CONTAINER_DISTANCE_SQR;
        }
        return false;
    }

    /**
     * 在菜单绑定方块实体时主动以服务端玩家上下文解包容器战利品表，修复结构容器空箱或缺失幸运加成问题。
     */
    public static void unpackContainerLootForPlayer(BlockEntity blockEntity, Player player) {
        if (!ApocalypseNowBugFixConfig.isContainerPlayerLootUnpackEnabled()) {
            return;
        }
        if (blockEntity instanceof RandomizableContainerBlockEntity randomizable
                && player instanceof ServerPlayer serverPlayer
                && !blockEntity.isRemoved()
                && !serverPlayer.isSpectator()) {
            randomizable.unpackLootTable(serverPlayer);
        }
    }

    /**
     * 统一在 BaseContainerBlockEntity#invalidateCaps 末尾联动释放模组方块实体持有的额外能力句柄。
     */
    public static void invalidateManagedBlockEntityCaps(Object blockEntity) {
        if (blockEntity instanceof ManagedCapHolder capHolder) {
            capHolder.apocbugfix$invalidateExtraCaps();
        }
        if (blockEntity instanceof ManagedFluidCapHolder fluidCapHolder) {
            fluidCapHolder.apocbugfix$invalidateFluidCap();
        }
    }

    /**
     * 释放方块实体各方向的物品能力句柄数组。
     */
    public static void invalidateHandlers(LazyOptional<? extends IItemHandler>[] handlers) {
        if (handlers == null) {
            return;
        }
        for (LazyOptional<? extends IItemHandler> handler : handlers) {
            if (handler != null) {
                handler.invalidate();
            }
        }
    }

    /**
     * 为油桶流体储罐创建可缓存的 LazyOptional 包装，避免在 Mixin 类内生成额外 lambda。
     */
    public static LazyOptional<IFluidHandler> wrapFluidHandler(IFluidHandler fluidHandler) {
        if (fluidHandler == null) {
            return LazyOptional.empty();
        }
        return LazyOptional.of(() -> fluidHandler);
    }

    /**
     * 返回缓存的容器槽位索引数组；伪容器或零槽容器统一返回共享空数组。
     */
    public static int[] getSlotsForContainer(Object blockEntity, int containerSize) {
        if (blockEntity instanceof PseudoContainerMarker || containerSize <= 0) {
            return EMPTY_SLOTS;
        }
        return CACHED_SLOTS_BY_SIZE.computeIfAbsent(containerSize, size -> {
            int[] slots = new int[size];
            for (int i = 0; i < size; i++) {
                slots[i] = i;
            }
            return slots;
        });
    }

    /**
     * 根据方块实体注册路径生成标准可翻译容器标题组件（container.apocalypsenow.<path>）。
     */
    public static Component getLocalizedContainerName(BlockEntity blockEntity) {
        if (blockEntity == null) {
            return null;
        }
        BlockEntityType<?> type = blockEntity.getType();
        if (type == null) {
            return null;
        }
        String langKey = CONTAINER_LANG_KEY_CACHE.computeIfAbsent(type, t -> {
            ResourceLocation registryName = ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(t);
            if (registryName == null) {
                return "";
            }
            return "container." + registryName.getNamespace() + "." + registryName.getPath();
        });
        if (langKey.isEmpty()) {
            return null;
        }
        return Component.translatable(langKey);
    }
}
