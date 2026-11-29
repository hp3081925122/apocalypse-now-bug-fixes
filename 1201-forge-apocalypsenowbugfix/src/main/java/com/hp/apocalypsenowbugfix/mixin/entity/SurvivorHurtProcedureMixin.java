package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.Survivor1EntityIsHurtProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为直接调用 Survivor1EntityIsHurtProcedure 时兜底加上仅服务端与 hasEffect 前置判断（MCR-27）。
 */
@Mixin(Survivor1EntityIsHurtProcedure.class)
public class SurvivorHurtProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardSurvivorHurtProcedure(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.onSurvivorActuallyHurt(entity);
        }
    }
}
