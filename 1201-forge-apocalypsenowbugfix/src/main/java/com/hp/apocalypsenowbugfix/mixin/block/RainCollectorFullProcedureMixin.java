package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.RainCollectorFullOnBlockRightClickedProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复满水雨水收集器右键取水时的客户端写块、吞桶、创造扣桶与 1 刻延迟队列丢桶问题（MCR-12/MCR-35）。
 */
@Mixin(RainCollectorFullOnBlockRightClickedProcedure.class)
public abstract class RainCollectorFullProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeRainCollectorFullClick(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleRainCollectorFullClick(world, x, y, z, entity);
        ci.cancel();
    }
}
