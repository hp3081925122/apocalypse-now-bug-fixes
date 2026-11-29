package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.ClimbingropeextensionupdatetickProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 接管攀岩绳延伸块计划刻逻辑：校验建筑下限与任意空气类型，仅服务端单次落绳或断裂自毁（MCR-10）。
 */
@Mixin(ClimbingropeextensionupdatetickProcedure.class)
public abstract class ClimbingRopeExtensionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeClimbingRopeExtensionTick(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleRopeExtensionTick(world, x, y, z, true);
        ci.cancel();
    }
}
