package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.ZombificationEffectStartedappliedProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将尸变触发时的硬编码英文动作栏提示转为标准可翻译键（MCR-43）。
 */
@Mixin(ZombificationEffectStartedappliedProcedure.class)
public abstract class ZombificationStartedMessageProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$localizeZombificationStarted(Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            return;
        }
        if (entity instanceof Player player && !player.level().isClientSide()) {
            player.displayClientMessage(ApocItemAndProcHelper.localizeMessage("I'm turning into one of them..."), true);
        }
        ci.cancel();
    }
}
