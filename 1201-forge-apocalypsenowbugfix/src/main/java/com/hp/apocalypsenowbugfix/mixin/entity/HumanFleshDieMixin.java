package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.CannibalEntity;
import net.mcreator.apocalypsenow.entity.Looter1Entity;
import net.mcreator.apocalypsenow.entity.Looter2Entity;
import net.mcreator.apocalypsenow.entity.Looter3Entity;
import net.mcreator.apocalypsenow.entity.Looter4Entity;
import net.mcreator.apocalypsenow.entity.Looter5Entity;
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
import net.mcreator.apocalypsenow.procedures.Survivor6EntityDiesProcedure;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复全部 16 个人类实体在 die() 中硬掉落人肉绕过 doMobLoot 与忽略抢夺附魔的问题（MCR-40）。
 */
@Mixin({
        CannibalEntity.class,
        Looter1Entity.class, Looter2Entity.class, Looter3Entity.class, Looter4Entity.class, Looter5Entity.class,
        Survivor1Entity.class, Survivor2Entity.class, Survivor3Entity.class, Survivor4Entity.class, Survivor5Entity.class,
        Survivor6Entity.class, Survivor7Entity.class, Survivor8Entity.class, Survivor9Entity.class, Survivor10Entity.class
})
public class HumanFleshDieMixin {
    @Redirect(
            method = "die",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/apocalypsenow/procedures/Survivor6EntityDiesProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
                    remap = false
            )
    )
    private void apocbugfix$skipRawHumanFleshDrop(LevelAccessor world, double x, double y, double z) {
        if (!ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            Survivor6EntityDiesProcedure.execute(world, x, y, z);
        }
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void apocbugfix$dropHumanFleshWithLooting(DamageSource source, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ApocEntityHelper.dropHumanFleshOnDeath((LivingEntity) (Object) this, source);
        }
    }
}
