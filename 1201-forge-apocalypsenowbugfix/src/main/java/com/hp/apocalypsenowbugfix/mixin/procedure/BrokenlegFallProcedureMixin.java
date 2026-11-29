package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.BrokenlegprocedureProcedure;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复落地骨折事件未排除创造模式、缓降、水中与干草块减伤，且因扣血前判血量导致满血高坠不骨折的问题（MCR-28）。
 */
@Mixin(BrokenlegprocedureProcedure.class)
public abstract class BrokenlegFallProcedureMixin {

    @Inject(method = "onEntityFall", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$handleBrokenLegFall(LivingFallEvent event, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.handleBrokenLegOnFall(event);
            ci.cancel();
        }
    }
}
