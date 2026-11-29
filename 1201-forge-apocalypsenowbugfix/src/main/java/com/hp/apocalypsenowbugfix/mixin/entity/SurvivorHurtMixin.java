package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.Survivor10Entity;
import net.mcreator.apocalypsenow.entity.Survivor1Entity;
import net.mcreator.apocalypsenow.entity.Survivor2Entity;
import net.mcreator.apocalypsenow.entity.Survivor3Entity;
import net.mcreator.apocalypsenow.entity.Survivor4Entity;
import net.mcreator.apocalypsenow.entity.Survivor5Entity;
import net.mcreator.apocalypsenow.entity.Survivor6Entity;
import net.mcreator.apocalypsenow.entity.Survivor7Entity;
import net.mcreator.apocalypsenow.entity.Survivor8Entity;
import net.mcreator.apocalypsenow.entity.Survivor9Entity;
import net.mcreator.apocalypsenow.procedures.Survivor1EntityIsHurtProcedure;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复全部 10 个幸存者在 super.hurt() 之前双端无条件移除 ONGUARD 的缺陷（MCR-21 / MCR-27），
 * 改为仅在服务端且确实受伤后，先判存在 ONGUARD 效果再安全移除。
 */
@Mixin({
        Survivor1Entity.class, Survivor2Entity.class, Survivor3Entity.class, Survivor4Entity.class, Survivor5Entity.class,
        Survivor6Entity.class, Survivor7Entity.class, Survivor8Entity.class, Survivor9Entity.class, Survivor10Entity.class
})
public class SurvivorHurtMixin {
    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/apocalypsenow/procedures/Survivor1EntityIsHurtProcedure;execute(Lnet/minecraft/world/entity/Entity;)V",
                    remap = false
            )
    )
    private void apocbugfix$skipPreHurtRemoveEffect(Entity entity) {
        if (!ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            Survivor1EntityIsHurtProcedure.execute(entity);
        }
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void apocbugfix$removeOnGuardAfterActualHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled() && cir.getReturnValueZ()) {
            ApocEntityHelper.onSurvivorActuallyHurt((Entity) (Object) this);
        }
    }
}
