package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.MilitaryMedicOnEntityTickUpdateProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复军医治疗光环每 tick 重置 20t 生命恢复导致 0 回血与发包风暴的问题（MCR-17 / MCR-27 / MCR-32）。
 */
@Mixin(MilitaryMedicOnEntityTickUpdateProcedure.class)
public class MilitaryMedicHealMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixMilitaryMedicHeal(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMilitaryNpcAiFixEnabled()) {
            ci.cancel();
            ApocEntityHelper.tickMilitaryMedicHeal(world, x, y, z);
        }
    }
}
