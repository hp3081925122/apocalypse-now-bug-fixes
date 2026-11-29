package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 阻止铁傀儡将友军军人与幸存者识别为敌对怪物而主动攻击（MCR-17）。
 */
@Mixin(IronGolem.class)
public class IronGolemFriendlyNpcMixin {
    @Inject(method = "canAttackType", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$ignoreFriendlyNpcType(EntityType<?> type, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isMilitaryNpcAiFixEnabled()
                && ApocEntityHelper.isFriendlyNpcType(type)) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(
            method = "doPush",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/IronGolem;setTarget(Lnet/minecraft/world/entity/LivingEntity;)V"
            )
    )
    private void apocbugfix$ignoreFriendlyPushTarget(IronGolem instance, LivingEntity target) {
        if (ApocalypseNowBugFixConfig.isMilitaryNpcAiFixEnabled()
                && ApocEntityHelper.isFriendlyNpc(target)) {
            return;
        }
        instance.setTarget(target);
    }
}
