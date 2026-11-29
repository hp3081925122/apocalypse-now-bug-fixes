package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.DropboxcommonOnBlockRightClickedProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将空投箱右键提示的硬编码英文改为可翻译键（MCR-43）。
 */
@Mixin(DropboxcommonOnBlockRightClickedProcedure.class)
public abstract class DropboxRightClickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$translateDropboxHint(Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() || !ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            return;
        }
        if (entity instanceof Player player && !player.level().isClientSide()) {
            player.displayClientMessage(Component.translatable("message.apocalypsenow.dropbox_break_to_open"), true);
        }
        ci.cancel();
    }
}
