package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.procedures.GpnveffectOnEffectActiveTickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 GPNVG 夜视效果每刻刷 3 刻闪烁夜视与脱帽同步 removeEffect 触发 CME 的缺陷（MCR-27/55）。
 */
@Mixin(GpnveffectOnEffectActiveTickProcedure.class)
public abstract class GpnveffectTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.tickNightVisionHelmetEffect(entity, ApocalypsenowModItems.GPNVG_18_HELMET_HELMET.get(), ApocalypsenowModMobEffects.GPNVEFFECT.get(), 4);
            ci.cancel();
        }
    }
}
