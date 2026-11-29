package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.PaetrolbarrelupdatetickProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 跳过油桶与轮胎堆旧版每 10 刻重复写火过程（已由原生 isFireSource 零成本替代，避免重复触发区块重编译）。
 */
@Mixin(PaetrolbarrelupdatetickProcedure.class)
public abstract class PaetrolbarrelTickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$skipLegacyBarrelFireWrite(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            ci.cancel();
        }
    }
}
