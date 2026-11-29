package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.SpikesonthegroundProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复金属尖刺与玻璃尖刺的双端扣血、摧毁非生物实体、无视创造及同刻双重触发问题（MCR-12/MCR-32/MCR-35）。
 */
@Mixin(SpikesonthegroundProcedure.class)
public abstract class SpikesHazardProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeGroundSpikesHazard(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleGroundSpikesHazard(world, entity);
        ci.cancel();
    }
}
