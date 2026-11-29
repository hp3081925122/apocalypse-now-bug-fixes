package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.RopeextensionupdatetickProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 接管普通绳索延伸块计划刻逻辑：校验建筑下限与任意空气类型，仅服务端单次落绳或断裂自毁（MCR-10）。
 */
@Mixin(RopeextensionupdatetickProcedure.class)
public abstract class RopeExtensionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeRopeExtensionTick(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleRopeExtensionTick(world, x, y, z, false);
        ci.cancel();
    }
}
