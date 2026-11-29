package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.procedures.NightvisioneffecttOnEffectActiveTickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复特战头盔夜视效果每刻刷 3 刻闪烁夜视与脱帽同步 removeEffect 触发 CME 的缺陷（MCR-27/55）。
 */
@Mixin(NightvisioneffecttOnEffectActiveTickProcedure.class)
public abstract class NightvisioneffecttTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.tickNightVisionHelmetEffect(entity, ApocalypsenowModItems.SPEC_OPS_HELMET.get(), ApocalypsenowModMobEffects.NIGHTVISIONEFFECTT.get(), 2);
            ci.cancel();
        }
    }
}
