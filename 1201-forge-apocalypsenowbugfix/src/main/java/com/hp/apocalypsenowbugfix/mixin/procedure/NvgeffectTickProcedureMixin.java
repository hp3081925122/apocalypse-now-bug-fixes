package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModMobEffects;
import net.mcreator.apocalypsenow.procedures.NvgeffectOnEffectActiveTickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复饰品夜视仪效果每刻刷 3 刻闪烁夜视与失去占位效果时同步 removeEffect 触发 CME 的缺陷（MCR-27/55）。
 */
@Mixin(NvgeffectOnEffectActiveTickProcedure.class)
public abstract class NvgeffectTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.tickNightVisionPlaceholderEffect(entity, ApocalypsenowModMobEffects.PLACEHOLDEREFFECTIGNORE.get(), ApocalypsenowModMobEffects.NVGEFFECT.get(), 2);
            ci.cancel();
        }
    }
}
