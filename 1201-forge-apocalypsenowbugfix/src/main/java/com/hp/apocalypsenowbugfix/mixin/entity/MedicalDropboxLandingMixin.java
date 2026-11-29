package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModBlocks;
import net.mcreator.apocalypsenow.procedures.MedicaldropboxhitthegroundProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复医疗空投箱落地转换过程：仅服务端执行、加 !isRemoved() 幂等锁、校验目标格可替换绝不覆盖基岩或箱子（MCR-12 / MCR-33）。
 */
@Mixin(MedicaldropboxhitthegroundProcedure.class)
public class MedicalDropboxLandingMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$safeMedicalDropboxLanding(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.handleDropboxLanding(world, x, y, z, entity, ApocalypsenowModBlocks.MEDICALAIRDROPBOX.get());
        }
    }
}
