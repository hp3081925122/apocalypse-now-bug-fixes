package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.BarbewireEntityCollidesInTheBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 14 种铁丝网与木刺方块的双端扣血、摧毁经验球/盔甲架/船/矿车、无视创造及同刻双重触发问题（MCR-12/MCR-32/MCR-35）。
 */
@Mixin(BarbewireEntityCollidesInTheBlockProcedure.class)
public abstract class BarbewireHazardProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeBarbedWireHazard(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleBarbedWireHazard(world, entity);
        ci.cancel();
    }
}
