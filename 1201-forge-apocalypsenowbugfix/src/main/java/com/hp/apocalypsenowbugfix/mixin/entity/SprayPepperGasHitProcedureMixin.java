package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.SpraypeppergasProjectileHitsLivingEntityProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复胡椒喷雾命中过程对 sourceentity == null 过度拦截的问题，使无主发射场景也可正常施加效果（MCR-19）。
 */
@Mixin(SpraypeppergasProjectileHitsLivingEntityProcedure.class)
public class SprayPepperGasHitProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixPepperGasHit(Entity entity, Entity sourceentity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.handlePepperGasHit(entity, sourceentity);
        }
    }
}
