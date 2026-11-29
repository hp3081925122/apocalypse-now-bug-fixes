package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.BeartrapactivatedEntityWalksOnTheBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复已触发捕兽夹每刻向延迟队列灌入重复任务、双端伤非生物实体及同刻双重扣血的问题（MCR-01/MCR-12/MCR-35）。
 */
@Mixin(BeartrapactivatedEntityWalksOnTheBlockProcedure.class)
public abstract class BeartrapActivatedProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeBeartrapActivatedHazard(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleBeartrapActivatedHazard(world, x, y, z, entity);
        ci.cancel();
    }
}
