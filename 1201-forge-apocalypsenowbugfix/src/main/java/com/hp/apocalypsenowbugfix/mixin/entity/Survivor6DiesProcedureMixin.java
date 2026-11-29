package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.Survivor6EntityDiesProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为直接调用 Survivor6EntityDiesProcedure 的场景兜底补齐服务端与 GameRules.RULE_DOMOBLOOT 校验（MCR-40）。
 */
@Mixin(Survivor6EntityDiesProcedure.class)
public class Survivor6DiesProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardHumanFleshProcedure(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.dropHumanFleshAt(world, x, y, z, 0);
        }
    }
}
