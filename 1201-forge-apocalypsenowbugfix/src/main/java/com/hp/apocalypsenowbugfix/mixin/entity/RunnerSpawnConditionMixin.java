package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.RunnerNaturalEntitySpawningConditionProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复奔跑僵尸（22 只）刷怪光照误检空气自发光度的问题，改为标准暗度、非和平、主世界与安全群系检查（MCR-15）。
 */
@Mixin(RunnerNaturalEntitySpawningConditionProcedure.class)
public class RunnerSpawnConditionMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixRunnersSpawnCondition(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(ApocEntityHelper.canSpawnRunners(world, x, y, z));
        }
    }
}
