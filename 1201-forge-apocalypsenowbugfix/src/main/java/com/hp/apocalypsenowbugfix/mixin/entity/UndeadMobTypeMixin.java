package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.entity.Crawler1Entity;
import net.mcreator.apocalypsenow.entity.Crawler2Entity;
import net.mcreator.apocalypsenow.entity.Crawler3Entity;
import net.mcreator.apocalypsenow.entity.Crawler4Entity;
import net.mcreator.apocalypsenow.entity.Runner57Entity;
import net.mcreator.apocalypsenow.entity.Walker16Entity;
import net.minecraft.world.entity.MobType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为漏设亡灵属性的 6 个僵尸实体补齐 MobType.UNDEAD（已同步根治 Walker16 人口密度递归风险）。
 */
@Mixin({
        Crawler1Entity.class,
        Crawler2Entity.class,
        Crawler3Entity.class,
        Crawler4Entity.class,
        Walker16Entity.class,
        Runner57Entity.class
})
public class UndeadMobTypeMixin {
    @Inject(method = "getMobType", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$returnUndeadMobType(CallbackInfoReturnable<MobType> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(MobType.UNDEAD);
        }
    }
}
