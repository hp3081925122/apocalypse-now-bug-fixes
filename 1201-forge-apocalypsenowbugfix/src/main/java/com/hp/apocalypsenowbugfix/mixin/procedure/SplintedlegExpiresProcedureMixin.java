package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.SplintedlegEffectExpiresProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截夹板固定效果的 removeAttributeModifiers 回调（防止续期/净化刷出永不消失的木板掉落物），
 * 改为在 ApocItemAndProcHelper 的 MobEffectEvent.Expired 中以正常生命周期掉落木板（MCR-25/40）。
 */
@Mixin(SplintedlegEffectExpiresProcedure.class)
public abstract class SplintedlegExpiresProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$suppressWrongRemoveCallback(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ci.cancel();
        }
    }
}
