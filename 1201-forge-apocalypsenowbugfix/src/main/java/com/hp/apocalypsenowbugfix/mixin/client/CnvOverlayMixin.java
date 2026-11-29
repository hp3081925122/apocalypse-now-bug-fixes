package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.client.screens.CnvOverlay;
import net.mcreator.apocalypsenow.procedures.CnvDisplayOverlayIngameProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复红光夜视覆盖层在未佩戴装备时每帧空跑 11 次 OpenGL 状态切换，并复用静态纹理缓存（MCR-39）。
 */
@Mixin(value = CnvOverlay.class, remap = false)
public abstract class CnvOverlayMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocfix$renderCnvOverlay(RenderGuiEvent.Pre event, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isClientRenderCacheEnabled()) {
            return;
        }
        Player entity = Minecraft.getInstance().player;
        boolean shouldDisplay = entity != null && CnvDisplayOverlayIngameProcedure.execute(entity);
        ApocClientHelper.renderHudOverlayIfActive(event, shouldDisplay, ApocClientHelper.CNV_OVERLAY_TEXTURE);
        ci.cancel();
    }
}
