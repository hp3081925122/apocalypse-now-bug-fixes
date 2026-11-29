package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.procedures.RednightvisioneffectOnEffectActiveTickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复民用红光夜视效果每刻刷 3 刻闪烁夜视与失去占位效果时同步 removeEffect 触发 CME 的缺陷（MCR-27/55）。
 */
@Mixin(RednightvisioneffectOnEffectActiveTickProcedure.class)
public abstract class RednightvisioneffectTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.tickNightVisionPlaceholderEffect(entity, ApocalypsenowModMobEffects.PLACEHOLDERCIVILIANEFFECT.get(), ApocalypsenowModMobEffects.REDNIGHTVISIONEFFECT.get(), 1);
            ci.cancel();
        }
    }
}
