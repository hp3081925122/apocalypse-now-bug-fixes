package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.HumansEntitySpawningConditionProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复人类生物刷怪过程缺失主世界维度限制的问题（坐标级群系与地表可见天空由 HumanSpawnPlacementMixin 联合校验，MCR-15）。
 */
@Mixin(HumansEntitySpawningConditionProcedure.class)
public class HumansSpawnConditionMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixHumansSpawnCondition(LevelAccessor world, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(ApocEntityHelper.canSpawnHumansInWorld(world));
        }
    }
}
