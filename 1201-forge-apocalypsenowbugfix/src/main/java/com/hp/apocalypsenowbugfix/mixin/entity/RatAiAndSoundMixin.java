package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.RatEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为老鼠补齐近战反击 AI，并在缺失 apocalypsenow:rat 音效时回退为安全的原版蠹虫环境音效（MCR-17）。
 */
@Mixin(RatEntity.class)
public class RatAiAndSoundMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void apocbugfix$addRatAttackGoal(CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ApocEntityHelper.addRatCombatGoal((PathfinderMob) (Object) this);
        }
    }

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$safeRatAmbientSound(CallbackInfoReturnable<SoundEvent> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(ApocEntityHelper.getSafeRatAmbientSound());
        }
    }
}
