package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.EletricfencePlayerStartsToDestroyProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 2 种电网方块双端执行、摧毁地面掉落物/经验球/盔甲架、无视创造及同刻双重触发问题（MCR-12/MCR-32/MCR-35）。
 */
@Mixin(EletricfencePlayerStartsToDestroyProcedure.class)
public abstract class ElectricFenceHazardProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeElectricFenceHazard(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleElectricFenceHazard(world, entity);
        ci.cancel();
    }
}
