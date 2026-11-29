package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.Military01Entity;
import net.mcreator.apocalypsenow.entity.Military02Entity;
import net.mcreator.apocalypsenow.entity.MilitaryMedicEntity;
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
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 取消 10 个幸存者与 3 个友军军人构造器默认强制持久化，使自然刷新的个体在远离玩家时可正常退场释放刷怪池；
 * 已被玩家命名或右键设为守卫交互过的个体仍自动保持持久不消失（MCR-14）。
 */
@Mixin({
        Survivor1Entity.class, Survivor2Entity.class, Survivor3Entity.class, Survivor4Entity.class, Survivor5Entity.class,
        Survivor6Entity.class, Survivor7Entity.class, Survivor8Entity.class, Survivor9Entity.class, Survivor10Entity.class,
        Military01Entity.class, Military02Entity.class, MilitaryMedicEntity.class
})
public class NaturalHumanDespawnMixin {
    @Inject(
            method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void apocbugfix$clearDefaultPersistence(CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ((MobPersistenceAccessor) this).apocbugfix$setPersistenceRequired(false);
        }
    }

    @Inject(method = "removeWhenFarAway", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$allowNaturalDespawn(double distanceToClosestPlayer, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(ApocEntityHelper.shouldNaturalHumanDespawn((Mob) (Object) this));
        }
    }
}
