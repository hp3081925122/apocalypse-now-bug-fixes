package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.ScratchEffectStartedappliedProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将抓伤触发时的硬编码英文动作栏提示转为标准可翻译键（MCR-43）。
 */
@Mixin(ScratchEffectStartedappliedProcedure.class)
public abstract class ScratchStartedMessageProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$localizeScratchStarted(Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            return;
        }
        if (entity instanceof Player player && !player.level().isClientSide()) {
            player.displayClientMessage(ApocItemAndProcHelper.localizeMessage("I got scratched"), true);
        }
        ci.cancel();
    }
}
