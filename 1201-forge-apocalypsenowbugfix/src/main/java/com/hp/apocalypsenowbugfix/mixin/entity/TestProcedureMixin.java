package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.TestProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复攀岩绳放置过程 TestProcedure：
 * 仅服务端执行、允许无主发射（entity == null）、修正 4 个方向坐标写反导致覆盖基岩/箱子的致命漏洞（MCR-12 / MCR-19 / MCR-33）。
 */
@Mixin(TestProcedure.class)
public class TestProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixClimbingRopePlacement(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.executeClimbingRopePlace(world, x, y, z, entity);
        }
    }
}
