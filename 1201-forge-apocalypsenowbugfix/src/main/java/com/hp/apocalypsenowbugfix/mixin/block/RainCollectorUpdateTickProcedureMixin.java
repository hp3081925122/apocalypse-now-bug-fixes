package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.RainCollectorUpdateTickProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复雨水收集器 1500 刻周期套 1600 刻全局延迟队列重叠堆积问题（MCR-10），改为直接同步判定雨天接满水。
 */
@Mixin(RainCollectorUpdateTickProcedure.class)
public abstract class RainCollectorUpdateTickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$immediateRainFill(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.tryFillRainCollectorImmediate(world, BlockPos.containing(x, y, z));
        ci.cancel();
    }
}
