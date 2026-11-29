package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.network.NigthvisionkeybindMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/**
 * 修复夜视按键网络包的多重缺陷（MCR-02/MCR-05/MCR-35）：
 * 1. registerMessage 移入 FMLCommonSetupEvent#enqueueWork 防止启动并发冲突；
 * 2. handler 严格校验方向与 sender != null；
 * 3. pressAction 拦截空实体、仅允许服务端存活非旁观玩家执行，并施加 5 刻服务端冷却防刷包。
 */
@Mixin(value = NigthvisionkeybindMessage.class, remap = false)
public abstract class NigthvisionkeybindMessageMixin {
    @Inject(method = "registerMessage", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$enqueueRegisterMessage(FMLCommonSetupEvent event, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        ApocCoreHelper.enqueueNightVisionMessageRegister(event);
        ci.cancel();
    }

    @Inject(method = "handler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardPacketHandler(
            NigthvisionkeybindMessage message,
            Supplier<NetworkEvent.Context> contextSupplier,
            CallbackInfo ci
    ) {
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        NetworkEvent.Context context = contextSupplier == null ? null : contextSupplier.get();
        if (context == null) {
            ci.cancel();
            return;
        }
        NetworkDirection direction = context.getDirection();
        if (direction == null || !direction.getReceptionSide().isServer() || context.getSender() == null) {
            context.setPacketHandled(true);
            ci.cancel();
        }
    }

    @Inject(method = "pressAction", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardPressAction(Player entity, int type, int pressedms, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            if (entity == null) {
                ci.cancel();
            }
            return;
        }
        if (entity == null || entity.level() == null || entity.level().isClientSide()) {
            ci.cancel();
            return;
        }
        if (!(entity instanceof ServerPlayer serverPlayer)
                || !serverPlayer.isAlive()
                || serverPlayer.isRemoved()
                || serverPlayer.isSpectator()
                || type != 0) {
            ci.cancel();
            return;
        }
        if (!ApocCoreHelper.tryConsumeNightVisionToggleCooldown(serverPlayer)) {
            ci.cancel();
        }
    }
}
