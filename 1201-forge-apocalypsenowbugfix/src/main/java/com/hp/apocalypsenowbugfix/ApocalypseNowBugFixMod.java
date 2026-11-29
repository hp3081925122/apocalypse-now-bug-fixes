package com.hp.apocalypsenowbugfix;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Apocalypse Now（末日降临）外部漏洞修复与性能优化补丁模组入口。
 */
@Mod(ApocalypseNowBugFixMod.MOD_ID)
public class ApocalypseNowBugFixMod {
    public static final String MOD_ID = "apocalypsenowbugfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    // 停服清理回调登记表，避免入口类直接耦合各类辅助实现
    private static final CopyOnWriteArrayList<Runnable> SERVER_STOP_HOOKS = new CopyOnWriteArrayList<>();

    public ApocalypseNowBugFixMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ApocalypseNowBugFixConfig.COMMON_SPEC, "apocalypsenowbugfix-common.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ApocalypseNowBugFixConfig.CLIENT_SPEC, "apocalypsenowbugfix-client.toml");

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onAddPackFinders);

        MinecraftForge.EVENT_BUS.addListener(this::onServerStopped);
    }

    /**
     * 登记服务端停止时的状态清理回调（如延迟任务队列、缓存表等）。
     */
    public static void registerServerStopHook(Runnable hook) {
        if (hook != null && !SERVER_STOP_HOOKS.contains(hook)) {
            SERVER_STOP_HOOKS.add(hook);
        }
    }

    private void onServerStopped(ServerStoppedEvent event) {
        for (Runnable hook : SERVER_STOP_HOOKS) {
            try {
                hook.run();
            } catch (Throwable t) {
                LOGGER.error("Error running server stop cleanup hook", t);
            }
        }
    }

    /**
     * 注册高优先级（Pack.Position.TOP）内置客户端覆盖资源包，确保修复后的自定义模型、纹理与翻译优先于原模组生效。
     */
    private void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        ModList.get().getModContainerById(MOD_ID).ifPresent(container -> {
            Path packPath = container.getModInfo().getOwningFile().getFile()
                    .findResource("resourcepacks/apocalypsenowbugfix_overrides");
            if (!Files.exists(packPath)) {
                LOGGER.warn("Built-in client override resource pack path missing: {}", packPath);
                return;
            }
            String packId = MOD_ID + ":client_overrides";
            Pack pack = Pack.readMetaAndCreate(
                    packId,
                    Component.literal("Apocalypse Now Bug Fixes Overrides"),
                    true,
                    id -> new PathPackResources(id, packPath, true),
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN
            );
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        });
    }
}
