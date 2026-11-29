package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.BandagedEffectExpiresProcedure;
import net.mcreator.apocalypsenow.procedures.BandageddEffectExpiresProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截挂在 removeAttributeModifiers 上的包扎到期过程（防止喝牛奶/续期/死亡刷血绷带与血破布），
 * 真实自然到期返还由 ApocItemAndProcHelper 的 MobEffectEvent.Expired 统一接管（MCR-25）。
 */
@Mixin({
        BandagedEffectExpiresProcedure.class,
        BandageddEffectExpiresProcedure.class
})
public abstract class PotionExpiresEntityOnlyMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$suppressWrongRemoveCallback(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ci.cancel();
        }
    }
}
