package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.InfectionaplyProcedure;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复亡灵攻击感染事件在客户端、已取消事件、无敌状态、创造模式与举盾格挡时仍触发咬伤/抓伤/流血的问题（MCR-28/29）。
 */
@Mixin(InfectionaplyProcedure.class)
public abstract class InfectionApplyProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$guardInfectionApply(LivingAttackEvent event, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()
                && ApocItemAndProcHelper.shouldSkipInfectionApply(event)) {
            ci.cancel();
        }
    }
}
