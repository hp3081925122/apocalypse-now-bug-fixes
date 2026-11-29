package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.client.screens.NveOverlay;
import net.mcreator.apocalypsenow.procedures.NveDisplayOverlayIngameProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复夜视仪覆盖层在未佩戴装备时每帧空跑 11 次 OpenGL 状态切换，并复用静态纹理缓存（MCR-39）。
 */
@Mixin(value = NveOverlay.class, remap = false)
public abstract class NveOverlayMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocfix$renderNveOverlay(RenderGuiEvent.Pre event, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isClientRenderCacheEnabled()) {
            return;
        }
        Player entity = Minecraft.getInstance().player;
        boolean shouldDisplay = entity != null && NveDisplayOverlayIngameProcedure.execute(entity);
        ApocClientHelper.renderHudOverlayIfActive(event, shouldDisplay, ApocClientHelper.NVE_OVERLAY_TEXTURE);
        ci.cancel();
    }
}
