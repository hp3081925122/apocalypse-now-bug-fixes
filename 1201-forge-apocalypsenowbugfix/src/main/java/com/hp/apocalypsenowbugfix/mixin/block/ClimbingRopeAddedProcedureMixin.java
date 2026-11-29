package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.ClimbingropeblockaddedProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复攀岩绳与攀岩绳挂钩放置时的客户端写块与双重音效问题（MCR-12/MCR-35）。
 */
@Mixin(ClimbingropeblockaddedProcedure.class)
public abstract class ClimbingRopeAddedProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeClimbingRopeAdded(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleRopeAdded(world, x, y, z, true);
        ci.cancel();
    }
}
