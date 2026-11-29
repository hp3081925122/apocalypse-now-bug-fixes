package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.BiteEffectExpiresProcedure;
import net.mcreator.apocalypsenow.procedures.BrokenlegEffectExpiresProcedure;
import net.mcreator.apocalypsenow.procedures.InfectionEffectExpiresProcedure;
import net.mcreator.apocalypsenow.procedures.PainEffectExpiresProcedure;
import net.mcreator.apocalypsenow.procedures.ScratchEffectExpiresProcedure;
import net.mcreator.apocalypsenow.procedures.ZombificationEffectExpiresProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截全部 6 个挂在 removeAttributeModifiers 上的负面药水到期过程（彻底根治喝牛奶/死亡/图腾触发 CME 崩服、暴毙与死循环），
 * 真实自然到期结算已全部迁移至 ApocItemAndProcHelper 的 MobEffectEvent.Expired + 刻末安全队列（MCR-25/55）。
 */
@Mixin({
        ScratchEffectExpiresProcedure.class,
        ZombificationEffectExpiresProcedure.class,
        BiteEffectExpiresProcedure.class,
        BrokenlegEffectExpiresProcedure.class,
        InfectionEffectExpiresProcedure.class,
        PainEffectExpiresProcedure.class
})
public abstract class PotionExpiresWorldEntityMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$suppressWrongRemoveCallback(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ci.cancel();
        }
    }
}
