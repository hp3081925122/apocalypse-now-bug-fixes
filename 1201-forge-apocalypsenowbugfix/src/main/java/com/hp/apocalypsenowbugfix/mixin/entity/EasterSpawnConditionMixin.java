package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.EasterbunnywalkerProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复复活节兔僵尸（Runner56）跨维度刷怪、热路径 Calendar 构造与暗度检查（MCR-15 / MCR-36）。
 */
@Mixin(EasterbunnywalkerProcedure.class)
public class EasterSpawnConditionMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixEasterSpawnCondition(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(ApocEntityHelper.canSpawnEasterWalker(world, x, y, z));
        }
    }
}
