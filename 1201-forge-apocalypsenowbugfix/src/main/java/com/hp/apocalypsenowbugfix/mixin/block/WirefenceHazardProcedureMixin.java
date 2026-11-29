package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.WirefenceEntityCollidesInTheBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复铁丝围栏的双端扣血、摧毁非生物实体、无视创造及同刻双重触发问题（MCR-12/MCR-32/MCR-35）。
 */
@Mixin(WirefenceEntityCollidesInTheBlockProcedure.class)
public abstract class WirefenceHazardProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeWireFenceHazard(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleWireFenceHazard(world, entity);
        ci.cancel();
    }
}
