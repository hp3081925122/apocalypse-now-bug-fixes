package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.ImprovisedgrenadeBulletHitsBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复土制手雷爆炸循环错误伤害参数 entity（远程反杀投掷者）、允许无主发射（entity == null）且仅伤害 LivingEntity（MCR-19 / MCR-32）。
 */
@Mixin(ImprovisedgrenadeBulletHitsBlockProcedure.class)
public class ImprovisedGrenadeProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixImprovisedGrenade(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.executeImprovisedGrenade(world, x, y, z, entity);
        }
    }
}
